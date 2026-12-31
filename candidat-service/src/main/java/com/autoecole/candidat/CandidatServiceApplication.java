package com.autoecole.candidat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice candidat-service (port 8081).
 * Gère les candidats et leurs catégories de permis (relation ManyToMany).
 */
@SpringBootApplication
public class CandidatServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CandidatServiceApplication.class, args);
    }
}
