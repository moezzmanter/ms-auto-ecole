package com.autoecole.seance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Microservice seance-service (port 8083).
 * Orchestre la planification des séances de code et de conduite :
 *   - Vérifie candidat et moniteur de façon SYNCHRONE via OpenFeign
 *   - Publie les événements de façon ASYNCHRONE via RabbitMQ
 */
@SpringBootApplication
@EnableFeignClients
public class SeanceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(SeanceServiceApplication.class, args);
    }
}
