package com.autoecole.moniteur.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MoniteurDTO {
    private Integer id;
    private String nom;
    private String prenom;
    private String telephone;
    private String email;
    private String specialite;
    private Boolean disponible;
    private Integer vehiculeId;
    private String vehiculeMatricule;
}
