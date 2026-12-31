package com.autoecole.moniteur.service;

import com.autoecole.moniteur.dto.MoniteurDTO;
import com.autoecole.moniteur.entity.Moniteur;
import com.autoecole.moniteur.entity.VehiculeEcole;
import com.autoecole.moniteur.mapper.MoniteurMapper;
import com.autoecole.moniteur.repository.MoniteurRepository;
import com.autoecole.moniteur.repository.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ServiceMoniteur implements IServiceMoniteur {

    private final MoniteurRepository moniteurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final MoniteurMapper moniteurMapper;

    @Override
    public MoniteurDTO addMoniteur(MoniteurDTO dto) {
        if (moniteurRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Un moniteur avec l'email '" + dto.getEmail() + "' existe déjà.");
        }
        Moniteur entity = moniteurMapper.toEntity(dto);
        if (dto.getVehiculeId() != null) {
            vehiculeRepository.findById(dto.getVehiculeId()).ifPresent(entity::setVehicule);
        }
        return moniteurMapper.toDTO(moniteurRepository.save(entity));
    }

    @Override
    public MoniteurDTO updateMoniteur(Integer id, MoniteurDTO dto) {
        Moniteur existing = moniteurRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setNom(dto.getNom());
        existing.setPrenom(dto.getPrenom());
        existing.setTelephone(dto.getTelephone());
        existing.setSpecialite(dto.getSpecialite() != null ? dto.getSpecialite().toUpperCase() : existing.getSpecialite());
        if (dto.getDisponible() != null) {
            existing.setDisponible(dto.getDisponible());
        }
        return moniteurMapper.toDTO(moniteurRepository.save(existing));
    }

    @Override
    public void deleteMoniteur(Integer id) {
        moniteurRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public MoniteurDTO getMoniteurById(Integer id) {
        return moniteurRepository.findById(id).map(moniteurMapper::toDTO).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MoniteurDTO> getAllMoniteurs() {
        return moniteurMapper.toDTOList(moniteurRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MoniteurDTO> getAllMoniteursPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return moniteurRepository.findAll(pageable).map(moniteurMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MoniteurDTO> getMoniteursBySpecialite(String specialite) {
        return moniteurMapper.toDTOList(moniteurRepository.findBySpecialiteIgnoreCase(specialite));
    }

    @Override
    public MoniteurDTO assignVehicule(Integer moniteurId, Integer vehiculeId) {
        Moniteur moniteur = moniteurRepository.findById(moniteurId).orElse(null);
        VehiculeEcole vehicule = vehiculeRepository.findById(vehiculeId).orElse(null);
        if (moniteur == null || vehicule == null) return null;
        moniteur.setVehicule(vehicule);
        return moniteurMapper.toDTO(moniteurRepository.save(moniteur));
    }

    @Override
    public VehiculeEcole addVehicule(VehiculeEcole vehicule) {
        if (vehiculeRepository.findByMatricule(vehicule.getMatricule()).isPresent()) {
            throw new IllegalArgumentException("Un véhicule avec le matricule '" + vehicule.getMatricule() + "' existe déjà.");
        }
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeEcole> getAllVehicules() {
        return vehiculeRepository.findAll();
    }
}
