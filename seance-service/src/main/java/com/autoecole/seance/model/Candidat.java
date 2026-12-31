package com.autoecole.seance.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Classe modèle (non entité) représentant les données récupérées de candidat-service via OpenFeign.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Candidat {
    private Integer id;
    private String cin;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private List<String> categoriesPermis;
}
