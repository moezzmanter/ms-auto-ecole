package com.autoecole.moniteur.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehicule_ecole")
public class VehiculeEcole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 30)
    private String matricule;

    @Column(nullable = false, length = 80)
    private String marque;

    @Column(nullable = false, length = 80)
    private String modele;

    @Column(name = "boite_vitesse", nullable = false, length = 20)
    private String boiteVitesse; // MANUELLE ou AUTOMATIQUE
}
