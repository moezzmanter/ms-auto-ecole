package com.autoecole.moniteur.mapper;

import com.autoecole.moniteur.dto.MoniteurDTO;
import com.autoecole.moniteur.entity.Moniteur;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MoniteurMapper {

    public Moniteur toEntity(MoniteurDTO dto) {
        if (dto == null) return null;
        Moniteur m = new Moniteur();
        m.setId(dto.getId());
        m.setNom(dto.getNom());
        m.setPrenom(dto.getPrenom());
        m.setTelephone(dto.getTelephone());
        m.setEmail(dto.getEmail());
        m.setSpecialite(dto.getSpecialite() != null ? dto.getSpecialite().toUpperCase() : "CONDUITE");
        m.setDisponible(dto.getDisponible() != null ? dto.getDisponible() : true);
        return m;
    }

    public MoniteurDTO toDTO(Moniteur entity) {
        if (entity == null) return null;
        Integer vehiculeId = entity.getVehicule() != null ? entity.getVehicule().getId() : null;
        String matricule = entity.getVehicule() != null ? entity.getVehicule().getMatricule() : null;
        return new MoniteurDTO(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getTelephone(),
                entity.getEmail(),
                entity.getSpecialite(),
                entity.getDisponible(),
                vehiculeId,
                matricule
        );
    }

    public List<MoniteurDTO> toDTOList(List<Moniteur> entities) {
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
