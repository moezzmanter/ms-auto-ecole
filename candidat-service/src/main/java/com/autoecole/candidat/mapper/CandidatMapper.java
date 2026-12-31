package com.autoecole.candidat.mapper;

import com.autoecole.candidat.dto.CandidatDTO;
import com.autoecole.candidat.entity.Candidat;
import com.autoecole.candidat.entity.CategoriePermis;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper bidirectionnel Entité <-> DTO pour Candidat.
 */
@Component
public class CandidatMapper {

    public Candidat toEntity(CandidatDTO dto) {
        if (dto == null) return null;
        Candidat candidat = new Candidat();
        candidat.setId(dto.getId());
        candidat.setCin(dto.getCin());
        candidat.setNom(dto.getNom());
        candidat.setPrenom(dto.getPrenom());
        candidat.setEmail(dto.getEmail());
        candidat.setTelephone(dto.getTelephone());
        candidat.setDateNaissance(dto.getDateNaissance());
        candidat.setAdresse(dto.getAdresse() != null ? dto.getAdresse() : "Sousse, Tunisie");
        candidat.setCategoriesPermis(new ArrayList<>());
        return candidat;
    }

    public CandidatDTO toDTO(Candidat entity) {
        if (entity == null) return null;
        List<String> codes = entity.getCategoriesPermis() == null
                ? new ArrayList<>()
                : entity.getCategoriesPermis().stream()
                    .map(CategoriePermis::getCode)
                    .collect(Collectors.toList());

        return new CandidatDTO(
                entity.getId(),
                entity.getCin(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getEmail(),
                entity.getTelephone(),
                entity.getDateNaissance(),
                entity.getAdresse(),
                codes
        );
    }

    public List<CandidatDTO> toDTOList(List<Candidat> entities) {
        return entities.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
