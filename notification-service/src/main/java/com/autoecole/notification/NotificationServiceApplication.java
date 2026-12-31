package com.autoecole.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice notification-service (port 8084).
 * Consomme les événements RabbitMQ émis par seance-service,
 * enregistre chaque notification en base de données MySQL
 * ET envoie un email réel via Mailpit (SMTP localhost:1025).
 */
@SpringBootApplication
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
