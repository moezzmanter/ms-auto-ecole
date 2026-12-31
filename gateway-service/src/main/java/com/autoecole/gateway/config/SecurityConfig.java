package com.autoecole.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

/**
 * Configuration de sécurité réactive (WebFlux) sur la passerelle Gateway.
 * Vérifie la signature HS512 du jeton JWT émis par auth-service pour toutes
 * les routes protégées avant de relayer la requête vers le microservice cible.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange
                        // Endpoints publics : login, inscription, Eureka, monitoring, Swagger
                        .pathMatchers(
                                "/eureka/**",
                                "/actuator/**",
                                "/auth-service/auth/login",
                                "/auth-service/auth/register",
                                "/*/swagger-ui/**",
                                "/*/swagger-ui.html",
                                "/*/v3/api-docs/**"
                        ).permitAll()
                        // Toutes les autres routes nécessitent un JWT valide (sinon HTTP 401)
                        .anyExchange().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }

    /**
     * Décodeur JWT réactif utilisant la même clé secrète HMAC-SHA512 que auth-service.
     */
    @Bean
    public ReactiveJwtDecoder reactiveJwtDecoder() {
        SecretKeySpec secretKeySpec = new SecretKeySpec(
                jwtSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA512"
        );
        return NimbusReactiveJwtDecoder
                .withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }
}
