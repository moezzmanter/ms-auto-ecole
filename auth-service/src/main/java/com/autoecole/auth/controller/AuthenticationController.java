package com.autoecole.auth.controller;

import com.autoecole.auth.dto.RoleToUserRequest;
import com.autoecole.auth.entities.AppRole;
import com.autoecole.auth.entities.AppUser;
import com.autoecole.auth.service.IServiceAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur d'administration des utilisateurs et des rôles.
 * Tous les endpoints sont strictement réservés au rôle ADMIN.
 */
@RestController
@RequestMapping("/registration")
@RequiredArgsConstructor
public class AuthenticationController {

    private final IServiceAuthentication authService;

    @Operation(summary = "Créer un nouvel utilisateur (ADMIN)")
    @PostMapping("/appuser")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody AppUser appUser) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.createAppUser(appUser));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Créer un nouveau rôle (ADMIN)")
    @PostMapping("/approle")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> createRole(@RequestBody AppRole appRole) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(authService.createAppRole(appRole));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Affecter un rôle existant à un utilisateur existant (ADMIN)")
    @PostMapping("/roletouser")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addRoleToUser(@RequestBody RoleToUserRequest request) {
        boolean assigned = authService.addRoleToUser(request.getUsername(), request.getRoleName());
        if (assigned) {
            return ResponseEntity.ok(Map.of("message", "Rôle attribué avec succès"));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "Utilisateur ou rôle introuvable"));
    }

    @Operation(summary = "Lister tous les utilisateurs (ADMIN)")
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<List<AppUser>> getAllUsers() {
        return ResponseEntity.ok(authService.getAllUsers());
    }
}
