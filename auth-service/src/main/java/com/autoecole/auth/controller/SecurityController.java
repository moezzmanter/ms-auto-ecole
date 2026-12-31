package com.autoecole.auth.controller;

import com.autoecole.auth.dto.LoginRequest;
import com.autoecole.auth.dto.RegisterRequest;
import com.autoecole.auth.entities.AppUser;
import com.autoecole.auth.service.IServiceAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Contrôleur principal d'authentification (Sign In, Sign Up, Profile).
 * Génère des jetons JWT signés avec HMAC-SHA512 valides 60 minutes.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class SecurityController {

    private final AuthenticationManager authenticationManager;
    private final JwtEncoder jwtEncoder;
    private final IServiceAuthentication authService;

    @Operation(summary = "Authentification (Sign In) — retourne un jeton JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Authentification réussie, JWT généré"),
            @ApiResponse(responseCode = "401", description = "Identifiants invalides")
    })
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );

            // Construction du scope contenant les rôles (ex: "ROLE_ADMIN ROLE_USER")
            String scope = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.joining(" "));

            Instant now = Instant.now();
            JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                    .issuedAt(now)
                    .expiresAt(now.plus(60, ChronoUnit.MINUTES))
                    .subject(request.getUsername())
                    .claim("scope", scope)
                    .build();

            JwtEncoderParameters params = JwtEncoderParameters.from(
                    JwsHeader.with(MacAlgorithm.HS512).build(),
                    claimsSet
            );

            String jwt = jwtEncoder.encode(params).getTokenValue();
            return ResponseEntity.ok(Map.of(
                    "access-token", jwt,
                    "token-type", "Bearer",
                    "expires-in", 3600,
                    "username", request.getUsername(),
                    "scope", scope
            ));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Username ou mot de passe incorrect"));
        }
    }

    @Operation(summary = "Inscription publique (Sign Up) — crée un utilisateur avec le rôle USER")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Compte créé avec succès"),
            @ApiResponse(responseCode = "409", description = "Username ou email déjà existant")
    })
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            AppUser user = new AppUser();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(request.getPassword());
            AppUser created = authService.createAppUser(user);
            authService.addRoleToUser(created.getUsername(), "USER");
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(authService.loadAppUserByUsername(created.getUsername()));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Afficher le profil de l'utilisateur authentifié")
    @GetMapping("/profile")
    public Authentication profile(Authentication authentication) {
        return authentication;
    }
}
