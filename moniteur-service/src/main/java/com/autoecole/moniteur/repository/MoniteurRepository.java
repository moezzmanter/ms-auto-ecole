package com.autoecole.moniteur.repository;

import com.autoecole.moniteur.entity.Moniteur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MoniteurRepository extends JpaRepository<Moniteur, Integer> {

    @Override
    @EntityGraph(attributePaths = {"vehicule"})
    List<Moniteur> findAll();

    @Override
    @EntityGraph(attributePaths = {"vehicule"})
    Page<Moniteur> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"vehicule"})
    Optional<Moniteur> findById(Integer id);

    Optional<Moniteur> findByEmail(String email);

    @EntityGraph(attributePaths = {"vehicule"})
    List<Moniteur> findBySpecialiteIgnoreCase(String specialite);
}
