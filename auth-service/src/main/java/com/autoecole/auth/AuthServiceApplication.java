package com.autoecole.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Microservice auth-service (port 8085).
 * Gère les utilisateurs (AppUser), les rôles (AppRole), l'inscription,
 * l'authentification et la génération/validation des jetons JWT (HS512).
 */
@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
