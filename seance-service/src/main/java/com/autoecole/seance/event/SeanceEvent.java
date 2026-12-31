package com.autoecole.seance.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Événement métier publié sur RabbitMQ lors de la création ou de l'annulation d'une séance.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceEvent {
    private Integer seanceId;
    private String eventType; // CREATED ou CANCELLED
    private String typeSeance;
    private LocalDateTime dateSeance;
    private Integer candidatId;
    private String candidatNom;
    private String candidatEmail;
    private Integer moniteurId;
    private String moniteurNom;
    private String moniteurEmail;
}
