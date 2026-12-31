package com.autoecole.candidat.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pattern DTO : expose uniquement les données nécessaires vers la couche présentation,
 * et remplace la liste d'entités CategoriePermis par la liste de leurs codes (ex: ["A", "B"]).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CandidatDTO {
    private Integer id;
    private String cin;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDate dateNaissance;
    private String adresse;
    private List<String> categoriesPermis = new ArrayList<>();
}
