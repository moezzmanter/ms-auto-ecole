package com.autoecole.moniteur.controller;

import com.autoecole.moniteur.dto.MoniteurDTO;
import com.autoecole.moniteur.entity.VehiculeEcole;
import com.autoecole.moniteur.service.IServiceMoniteur;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/moniteurs")
@RequiredArgsConstructor
public class MoniteurRestController {

    private final IServiceMoniteur serviceMoniteur;

    @Operation(summary = "Lister tous les moniteurs")
    @GetMapping
    public ResponseEntity<List<MoniteurDTO>> getAll() {
        return ResponseEntity.ok(serviceMoniteur.getAllMoniteurs());
    }

    @Operation(summary = "Lister les moniteurs avec pagination")
    @GetMapping("/page")
    public ResponseEntity<Page<MoniteurDTO>> getPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(serviceMoniteur.getAllMoniteursPaginated(page, size));
    }

    @Operation(summary = "Rechercher un moniteur par ID")
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        MoniteurDTO dto = serviceMoniteur.getMoniteurById(id);
        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Moniteur introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Lister les moniteurs par spécialité (CODE / CONDUITE)")
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<MoniteurDTO>> getBySpecialite(@PathVariable String specialite) {
        return ResponseEntity.ok(serviceMoniteur.getMoniteursBySpecialite(specialite));
    }

    @Operation(summary = "Ajouter un moniteur (ADMIN)")
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> add(@RequestBody MoniteurDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(serviceMoniteur.addMoniteur(dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Modifier un moniteur (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody MoniteurDTO dto) {
        MoniteurDTO updated = serviceMoniteur.updateMoniteur(id, dto);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Moniteur introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Supprimer un moniteur (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (serviceMoniteur.getMoniteurById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Moniteur introuvable avec l'id " + id));
        }
        serviceMoniteur.deleteMoniteur(id);
        return ResponseEntity.ok(Map.of("message", "Moniteur supprimé avec succès"));
    }

    @Operation(summary = "Affecter un véhicule-école à un moniteur (ADMIN)")
    @PostMapping("/{moniteurId}/vehicules/{vehiculeId}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> assignVehicule(@PathVariable Integer moniteurId, @PathVariable Integer vehiculeId) {
        MoniteurDTO updated = serviceMoniteur.assignVehicule(moniteurId, vehiculeId);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Moniteur ou véhicule introuvable"));
        }
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Lister tous les véhicules-école")
    @GetMapping("/vehicules")
    public ResponseEntity<List<VehiculeEcole>> getAllVehicules() {
        return ResponseEntity.ok(serviceMoniteur.getAllVehicules());
    }

    @Operation(summary = "Ajouter un véhicule-école (ADMIN)")
    @PostMapping("/vehicules")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addVehicule(@RequestBody VehiculeEcole vehicule) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(serviceMoniteur.addVehicule(vehicule));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }
}
