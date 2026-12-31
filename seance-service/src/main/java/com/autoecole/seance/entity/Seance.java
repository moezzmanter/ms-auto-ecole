package com.autoecole.seance.entity;

import com.autoecole.seance.model.Candidat;
import com.autoecole.seance.model.Moniteur;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Entité Séance (code ou conduite).
 * Stocke uniquement les identifiants distants (candidatId, moniteurId) en BD.
 * Les objets candidat et moniteur sont annotés @Transient et enrichis via OpenFeign.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "seance")
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", shape = JsonFormat.Shape.STRING)
    @Column(name = "date_seance", nullable = false)
    private LocalDateTime dateSeance;

    @Column(name = "type_seance", nullable = false, length = 30)
    private String typeSeance; // CODE ou CONDUITE

    @Column(nullable = false, length = 30)
    private String statut = "PLANIFIEE"; // PLANIFIEE, TERMINEE, ANNULEE

    @Column(length = 255)
    private String remarque;

    @Column(name = "candidat_id", nullable = false)
    private Integer candidatId;

    @Transient
    private Candidat candidat;

    @Column(name = "moniteur_id", nullable = false)
    private Integer moniteurId;

    @Transient
    private Moniteur moniteur;
}
