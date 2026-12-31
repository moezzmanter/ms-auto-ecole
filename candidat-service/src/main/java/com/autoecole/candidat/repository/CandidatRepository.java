package com.autoecole.candidat.repository;

import com.autoecole.candidat.entity.Candidat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidatRepository extends JpaRepository<Candidat, Integer> {

    // Requêtes dérivées (Derived Query Methods)
    @EntityGraph(attributePaths = {"categoriesPermis"})
    Optional<Candidat> findByCin(String cin);

    Optional<Candidat> findByEmail(String email);

    // Solution N+1 #1 : @EntityGraph pour charger les catégories en une seule requête
    @Override
    @EntityGraph(attributePaths = {"categoriesPermis"})
    List<Candidat> findAll();

    @Override
    @EntityGraph(attributePaths = {"categoriesPermis"})
    Page<Candidat> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"categoriesPermis"})
    Optional<Candidat> findById(Integer id);

    // Solution N+1 #2 : JPQL JOIN FETCH pour filtrer par code de permis
    @Query("SELECT DISTINCT c FROM Candidat c JOIN FETCH c.categoriesPermis cp WHERE cp.code = :code")
    List<Candidat> findByCategorieCode(@Param("code") String code);
}
