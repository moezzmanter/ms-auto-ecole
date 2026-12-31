package com.autoecole.moniteur.repository;

import com.autoecole.moniteur.entity.VehiculeEcole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<VehiculeEcole, Integer> {
    Optional<VehiculeEcole> findByMatricule(String matricule);
}
