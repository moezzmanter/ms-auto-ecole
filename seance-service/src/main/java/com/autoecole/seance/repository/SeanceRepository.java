package com.autoecole.seance.repository;

import com.autoecole.seance.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeanceRepository extends JpaRepository<Seance, Integer> {

    // Requêtes dérivées anti-chevauchement horaire
    Optional<Seance> findByCandidatIdAndDateSeance(Integer candidatId, LocalDateTime dateSeance);
    Optional<Seance> findByMoniteurIdAndDateSeance(Integer moniteurId, LocalDateTime dateSeance);

    List<Seance> findByCandidatId(Integer candidatId);
    List<Seance> findByMoniteurId(Integer moniteurId);
    List<Seance> findByDateSeanceBetween(LocalDateTime start, LocalDateTime end);
}
