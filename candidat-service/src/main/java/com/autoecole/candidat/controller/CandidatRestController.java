package com.autoecole.candidat.controller;

import com.autoecole.candidat.dto.CandidatDTO;
import com.autoecole.candidat.entity.CategoriePermis;
import com.autoecole.candidat.service.IServiceCandidat;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/candidats")
@RequiredArgsConstructor
public class CandidatRestController {

    private final IServiceCandidat serviceCandidat;

    @Operation(summary = "Lister tous les candidats (sans N+1 grâce à @EntityGraph)")
    @GetMapping
    public ResponseEntity<List<CandidatDTO>> getAll() {
        return ResponseEntity.ok(serviceCandidat.getAllCandidats());
    }

    @Operation(summary = "Lister les candidats avec pagination")
    @GetMapping("/page")
    public ResponseEntity<Page<CandidatDTO>> getPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return ResponseEntity.ok(serviceCandidat.getAllCandidatsPaginated(page, size));
    }

    @Operation(summary = "Rechercher un candidat par son ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Candidat trouvé",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = CandidatDTO.class))),
            @ApiResponse(responseCode = "404", description = "Candidat introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        CandidatDTO dto = serviceCandidat.getCandidatById(id);
        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Candidat introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Rechercher un candidat par son CIN")
    @GetMapping("/cin/{cin}")
    public ResponseEntity<?> getByCin(@PathVariable String cin) {
        CandidatDTO dto = serviceCandidat.getCandidatByCin(cin);
        if (dto == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Aucun candidat trouvé avec le CIN " + cin));
        }
        return ResponseEntity.ok(dto);
    }

    @Operation(summary = "Lister les candidats préparant une catégorie de permis (ex: B)")
    @GetMapping("/categorie/{code}")
    public ResponseEntity<List<CandidatDTO>> getByCategorie(@PathVariable String code) {
        return ResponseEntity.ok(serviceCandidat.getCandidatsByCategorie(code));
    }

    @Operation(summary = "Ajouter un candidat (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Candidat créé"),
            @ApiResponse(responseCode = "409", description = "CIN ou email déjà existant")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> add(@RequestBody CandidatDTO dto) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(serviceCandidat.addCandidat(dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }

    @Operation(summary = "Modifier un candidat (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> update(@PathVariable Integer id, @RequestBody CandidatDTO dto) {
        CandidatDTO updated = serviceCandidat.updateCandidat(id, dto);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Candidat introuvable avec l'id " + id));
        }
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Supprimer un candidat (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (serviceCandidat.getCandidatById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Candidat introuvable avec l'id " + id));
        }
        serviceCandidat.deleteCandidat(id);
        return ResponseEntity.ok(Map.of("message", "Candidat supprimé avec succès"));
    }

    @Operation(summary = "Associer une catégorie de permis à un candidat (ADMIN)")
    @PostMapping("/{candidatId}/categories/{categorieId}")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addCategorieToCandidat(@PathVariable Integer candidatId,
                                                    @PathVariable Integer categorieId) {
        CandidatDTO updated = serviceCandidat.addCategorieToCandidat(candidatId, categorieId);
        if (updated == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Candidat ou catégorie introuvable"));
        }
        return ResponseEntity.ok(updated);
    }

    @Operation(summary = "Lister toutes les catégories de permis")
    @GetMapping("/categories")
    public ResponseEntity<List<CategoriePermis>> getAllCategories() {
        return ResponseEntity.ok(serviceCandidat.getAllCategories());
    }

    @Operation(summary = "Créer une catégorie de permis (ADMIN)")
    @PostMapping("/categories")
    @PreAuthorize("hasAuthority('SCOPE_ROLE_ADMIN')")
    public ResponseEntity<?> addCategorie(@RequestBody CategoriePermis categorie) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(serviceCandidat.addCategorie(categorie));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
        }
    }
}
