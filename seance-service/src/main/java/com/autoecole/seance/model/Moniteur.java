package com.autoecole.seance.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Classe modèle (non entité) représentant les données récupérées de moniteur-service via OpenFeign.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Moniteur {
    private Integer id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String specialite;
    private Boolean disponible;
    private String vehiculeMatricule;
}
