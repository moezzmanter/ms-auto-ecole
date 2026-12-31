package com.autoecole.candidat.service;

import com.autoecole.candidat.dto.CandidatDTO;
import com.autoecole.candidat.entity.Candidat;
import com.autoecole.candidat.entity.CategoriePermis;
import com.autoecole.candidat.mapper.CandidatMapper;
import com.autoecole.candidat.repository.CandidatRepository;
import com.autoecole.candidat.repository.CategoriePermisRepository;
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
public class ServiceCandidat implements IServiceCandidat {

    private final CandidatRepository candidatRepository;
    private final CategoriePermisRepository categoriePermisRepository;
    private final CandidatMapper candidatMapper;

    @Override
    public CandidatDTO addCandidat(CandidatDTO dto) {
        if (candidatRepository.findByCin(dto.getCin()).isPresent()) {
            throw new IllegalArgumentException("Un candidat avec le CIN '" + dto.getCin() + "' existe déjà.");
        }
        if (candidatRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Un candidat avec l'email '" + dto.getEmail() + "' existe déjà.");
        }
        Candidat entity = candidatMapper.toEntity(dto);
        // Affecter éventuellement les catégories fournies par code
        if (dto.getCategoriesPermis() != null) {
            for (String code : dto.getCategoriesPermis()) {
                categoriePermisRepository.findByCode(code.toUpperCase())
                        .ifPresent(cat -> entity.getCategoriesPermis().add(cat));
            }
        }
        return candidatMapper.toDTO(candidatRepository.save(entity));
    }

    @Override
    public CandidatDTO updateCandidat(Integer id, CandidatDTO dto) {
        Candidat existing = candidatRepository.findById(id).orElse(null);
        if (existing == null) return null;
        existing.setNom(dto.getNom());
        existing.setPrenom(dto.getPrenom());
        existing.setTelephone(dto.getTelephone());
        existing.setDateNaissance(dto.getDateNaissance());
        if (dto.getAdresse() != null) {
            existing.setAdresse(dto.getAdresse());
        }
        return candidatMapper.toDTO(candidatRepository.save(existing));
    }

    @Override
    public void deleteCandidat(Integer id) {
        candidatRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidatDTO getCandidatById(Integer id) {
        return candidatRepository.findById(id).map(candidatMapper::toDTO).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public CandidatDTO getCandidatByCin(String cin) {
        return candidatRepository.findByCin(cin).map(candidatMapper::toDTO).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidatDTO> getAllCandidats() {
        return candidatMapper.toDTOList(candidatRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CandidatDTO> getAllCandidatsPaginated(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        return candidatRepository.findAll(pageable).map(candidatMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CandidatDTO> getCandidatsByCategorie(String code) {
        return candidatMapper.toDTOList(candidatRepository.findByCategorieCode(code.toUpperCase()));
    }

    @Override
    public CandidatDTO addCategorieToCandidat(Integer candidatId, Integer categorieId) {
        Candidat candidat = candidatRepository.findById(candidatId).orElse(null);
        CategoriePermis categorie = categoriePermisRepository.findById(categorieId).orElse(null);
        if (candidat == null || categorie == null) return null;

        boolean alreadyHas = candidat.getCategoriesPermis().stream()
                .anyMatch(c -> c.getId().equals(categorieId));
        if (!alreadyHas) {
            candidat.getCategoriesPermis().add(categorie);
            candidat = candidatRepository.save(candidat);
        }
        return candidatMapper.toDTO(candidat);
    }

    @Override
    public CategoriePermis addCategorie(CategoriePermis categorie) {
        categorie.setCode(categorie.getCode().toUpperCase());
        if (categoriePermisRepository.findByCode(categorie.getCode()).isPresent()) {
            throw new IllegalArgumentException("La catégorie '" + categorie.getCode() + "' existe déjà.");
        }
        return categoriePermisRepository.save(categorie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoriePermis> getAllCategories() {
        return categoriePermisRepository.findAll();
    }
}
