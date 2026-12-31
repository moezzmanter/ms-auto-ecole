package com.autoecole.notification.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Copie locale de la structure d'événement reçue depuis RabbitMQ (même schéma JSON que seance-service).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceEvent {
    private Integer seanceId;
    private String eventType;
    private String typeSeance;
    private LocalDateTime dateSeance;
    private Integer candidatId;
    private String candidatNom;
    private String candidatEmail;
    private Integer moniteurId;
    private String moniteurNom;
    private String moniteurEmail;
}
