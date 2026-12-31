package com.autoecole.notification.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "seance_id", nullable = false)
    private Integer seanceId;

    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType; // CREATED ou CANCELLED

    @Column(name = "destinataire_email", nullable = false, length = 150)
    private String destinataireEmail;

    @Column(nullable = false, length = 200)
    private String sujet;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(name = "email_envoye", nullable = false)
    private Boolean emailEnvoye = false;

    @Column(nullable = false)
    private Boolean lu = false;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", shape = JsonFormat.Shape.STRING)
    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();
}
