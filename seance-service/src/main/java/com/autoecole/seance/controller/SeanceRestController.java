package com.autoecole.seance.controller;

import com.autoecole.seance.entity.Seance;
import com.autoecole.seance.service.IServiceSeance;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/seances")
@RequiredArgsConstructor
public class SeanceRestController {

    private final IServiceSeance serviceSeance;

    @Operation(summary = "Lister toutes les séances (enrichies via OpenFeign)")
    @GetMapping
    public ResponseEntity<List<Seance>> getAll() {
        return ResponseEntity.ok(serviceSeance.getAllSeances());
    }

    @Operation(summary = "Lister les séances avec pagination")
    @GetMapping("/page")
    public ResponseEntity<Page<Seance>> getPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(serviceSeance.getAllSeancesPaginated(page, size));
    }

    @Operation(summary = "Rechercher une séance par ID (enrichie avec candidat & moniteur)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Séance trouvée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Seance.class))),
            @ApiResponse(responseCode = "404", description = "Séance introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        Seance seance = serviceSeance.getSeanceById(id);
        if (seance == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Séance introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(seance);
    }

    @Operation(summary = "Rechercher les séances d'une date donnée (format yyyy-MM-dd)")
    @GetMapping("/by-date")
    public ResponseEntity<List<Seance>> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(serviceSeance.getSeancesByDate(date));
    }

    @Operation(summary = "Lister les séances d'un candidat")
    @GetMapping("/candidat/{candidatId}")
    public ResponseEntity<List<Seance>> getByCandidat(@PathVariable Integer candidatId) {
        return ResponseEntity.ok(serviceSeance.getSeancesByCandidat(candidatId));
    }

    @Operation(summary = "Lister les séances d'un moniteur")
    @GetMapping("/moniteur/{moniteurId}")
    public ResponseEntity<List<Seance>> getByMoniteur(@PathVariable Integer moniteurId) {
        return ResponseEntity.ok(serviceSeance.getSeancesByMoniteur(moniteurId));
    }

    @Operation(summary = "Planifier une nouvelle séance (ADMIN) — vérifie via OpenFeign & notifie via RabbitMQ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Séance créée",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = Seance.class))),
            @ApiResponse(responseCode = "404", description = "Candidat ou moniteur introuvable"),
            @ApiResponse(responseCode = "409", description = "Chevauchement horaire détecté")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> add(@RequestBody Seance seance) {
        try {
            Seance created = serviceSeance.addSeance(seance);
            if (created == null) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("error", "La séance ne peut pas être créée : chevauchement horaire pour le candidat ou le moniteur."));
            }
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Annuler une séance (ADMIN) — publie un événement RabbitMQ CANCELLED")
    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> cancel(@PathVariable Integer id) {
        Seance cancelled = serviceSeance.cancelSeance(id);
        if (cancelled == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Séance introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(cancelled);
    }
}
