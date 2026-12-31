package com.autoecole.seance.service;

import com.autoecole.seance.clients.CandidatRestClient;
import com.autoecole.seance.clients.MoniteurRestClient;
import com.autoecole.seance.configuration.RabbitConfig;
import com.autoecole.seance.entity.Seance;
import com.autoecole.seance.event.SeanceEvent;
import com.autoecole.seance.model.Candidat;
import com.autoecole.seance.model.Moniteur;
import com.autoecole.seance.repository.SeanceRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ServiceSeance implements IServiceSeance {

    private final SeanceRepository seanceRepository;
    private final CandidatRestClient candidatRestClient;
    private final MoniteurRestClient moniteurRestClient;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public Seance addSeance(Seance seance) {
        // 1. Vérification de chevauchement horaire (candidat & moniteur)
        Optional<Seance> conflictCandidat = seanceRepository
                .findByCandidatIdAndDateSeance(seance.getCandidatId(), seance.getDateSeance());
        Optional<Seance> conflictMoniteur = seanceRepository
                .findByMoniteurIdAndDateSeance(seance.getMoniteurId(), seance.getDateSeance());

        if (conflictCandidat.isPresent() || conflictMoniteur.isPresent()) {
            return null;
        }

        // 2. Communication SYNCHRONE via OpenFeign : vérification d'existence + récupération détails
        Candidat candidat = fetchCandidatOrThrow(seance.getCandidatId());
        Moniteur moniteur = fetchMoniteurOrThrow(seance.getMoniteurId());

        seance.setTypeSeance(seance.getTypeSeance() != null ? seance.getTypeSeance().toUpperCase() : "CONDUITE");
        seance.setStatut("PLANIFIEE");
        Seance saved = seanceRepository.save(seance);
        saved.setCandidat(candidat);
        saved.setMoniteur(moniteur);

        // 3. Communication ASYNCHRONE via RabbitMQ : publication de l'événement SeanceEvent
        publishEvent(saved, candidat, moniteur, "CREATED", RabbitConfig.ROUTING_KEY_SEANCE_CREATED);

        return saved;
    }

    @Override
    public Seance cancelSeance(Integer id) {
        Seance seance = seanceRepository.findById(id).orElse(null);
        if (seance == null) return null;

        seance.setStatut("ANNULEE");
        Seance updated = seanceRepository.save(seance);
        enrichSeance(updated);

        // Publication asynchrone de l'annulation
        publishEvent(updated, updated.getCandidat(), updated.getMoniteur(),
                "CANCELLED", RabbitConfig.ROUTING_KEY_SEANCE_CANCELLED);
        return updated;
    }

    @Override
    @Transactional(readOnly = true)
    public Seance getSeanceById(Integer id) {
        Seance seance = seanceRepository.findById(id).orElse(null);
        if (seance != null) {
            enrichSeance(seance);
        }
        return seance;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> getAllSeances() {
        List<Seance> seances = seanceRepository.findAll();
        seances.forEach(this::enrichSeance);
        return seances;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Seance> getAllSeancesPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Seance> result = seanceRepository.findAll(pageable);
        result.getContent().forEach(this::enrichSeance);
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> getSeancesByDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Seance> seances = seanceRepository.findByDateSeanceBetween(start, end);
        seances.forEach(this::enrichSeance);
        return seances;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> getSeancesByCandidat(Integer candidatId) {
        List<Seance> seances = seanceRepository.findByCandidatId(candidatId);
        seances.forEach(this::enrichSeance);
        return seances;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Seance> getSeancesByMoniteur(Integer moniteurId) {
        List<Seance> seances = seanceRepository.findByMoniteurId(moniteurId);
        seances.forEach(this::enrichSeance);
        return seances;
    }

    private Candidat fetchCandidatOrThrow(Integer candidatId) {
        try {
            return candidatRestClient.getCandidatById(candidatId);
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Candidat introuvable avec l'id " + candidatId);
        }
    }

    private Moniteur fetchMoniteurOrThrow(Integer moniteurId) {
        try {
            return moniteurRestClient.getMoniteurById(moniteurId);
        } catch (FeignException.NotFound ex) {
            throw new IllegalArgumentException("Moniteur introuvable avec l'id " + moniteurId);
        }
    }

    private void enrichSeance(Seance seance) {
        try {
            seance.setCandidat(candidatRestClient.getCandidatById(seance.getCandidatId()));
        } catch (Exception ex) {
            log.warn("Impossible de récupérer le candidat {} via OpenFeign : {}", seance.getCandidatId(), ex.getMessage());
        }
        try {
            seance.setMoniteur(moniteurRestClient.getMoniteurById(seance.getMoniteurId()));
        } catch (Exception ex) {
            log.warn("Impossible de récupérer le moniteur {} via OpenFeign : {}", seance.getMoniteurId(), ex.getMessage());
        }
    }

    private void publishEvent(Seance seance, Candidat candidat, Moniteur moniteur,
                              String eventType, String routingKey) {
        SeanceEvent event = new SeanceEvent(
                seance.getId(),
                eventType,
                seance.getTypeSeance(),
                seance.getDateSeance(),
                seance.getCandidatId(),
                candidat != null ? candidat.getPrenom() + " " + candidat.getNom() : "Candidat #" + seance.getCandidatId(),
                candidat != null ? candidat.getEmail() : null,
                seance.getMoniteurId(),
                moniteur != null ? moniteur.getPrenom() + " " + moniteur.getNom() : "Moniteur #" + seance.getMoniteurId(),
                moniteur != null ? moniteur.getEmail() : null
        );
        rabbitTemplate.convertAndSend(RabbitConfig.SEANCES_EXCHANGE, routingKey, event);
        log.info("Événement RabbitMQ publié [{}] sur routingKey={} pour seanceId={}",
                eventType, routingKey, seance.getId());
    }
}
