package com.autoecole.candidat.repository;

import com.autoecole.candidat.entity.CategoriePermis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriePermisRepository extends JpaRepository<CategoriePermis, Integer> {
    Optional<CategoriePermis> findByCode(String code);
}
