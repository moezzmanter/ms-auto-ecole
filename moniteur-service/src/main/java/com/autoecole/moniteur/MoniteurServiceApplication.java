package com.autoecole.moniteur;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice moniteur-service (port 8082).
 * Gère les moniteurs et les véhicules-école (relation ManyToOne).
 */
@SpringBootApplication
public class MoniteurServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MoniteurServiceApplication.class, args);
    }
}
