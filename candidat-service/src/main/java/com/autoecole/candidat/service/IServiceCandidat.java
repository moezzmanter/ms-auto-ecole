package com.autoecole.candidat.service;

import com.autoecole.candidat.dto.CandidatDTO;
import com.autoecole.candidat.entity.CategoriePermis;
import org.springframework.data.domain.Page;

import java.util.List;

public interface IServiceCandidat {
    CandidatDTO addCandidat(CandidatDTO dto);
    CandidatDTO updateCandidat(Integer id, CandidatDTO dto);
    void deleteCandidat(Integer id);
    CandidatDTO getCandidatById(Integer id);
    CandidatDTO getCandidatByCin(String cin);
    List<CandidatDTO> getAllCandidats();
    Page<CandidatDTO> getAllCandidatsPaginated(int page, int size);
    List<CandidatDTO> getCandidatsByCategorie(String code);
    CandidatDTO addCategorieToCandidat(Integer candidatId, Integer categorieId);

    CategoriePermis addCategorie(CategoriePermis categorie);
    List<CategoriePermis> getAllCategories();
}
