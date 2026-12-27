package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.dto.SuiviColisResponse;
import tn.fst.spring.livraisoncolis.enums.StatutColis;
import tn.fst.spring.livraisoncolis.service.IColisService;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/colis")
@RequiredArgsConstructor
@Tag(name = "Colis", description = "Gestion des colis et de leur suivi")
public class ColisController {

    private final IColisService colisService;

    @PostMapping
    @Operation(summary = "Créer un nouveau colis")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Colis créé"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Expéditeur ou destinataire introuvable")
    })
    public ResponseEntity<ColisResponse> creer(@Valid @RequestBody ColisRequest request) {
        ColisResponse response = colisService.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    @Operation(summary = "Lister tous les colis (paginé)")
    public ResponseEntity<Page<ColisResponse>> listerTous(
            @ParameterObject
            @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(colisService.listerTous(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un colis par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colis trouvé"),
            @ApiResponse(responseCode = "404", description = "Colis introuvable")
    })
    public ResponseEntity<ColisResponse> trouverParId(@PathVariable Long id) {
        return ResponseEntity.ok(colisService.trouverParId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un colis")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Colis modifié"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Colis, expéditeur ou destinataire introuvable"),
            @ApiResponse(responseCode = "409", description = "Modification interdite par une règle métier")
    })
    public ResponseEntity<ColisResponse> modifier(
            @PathVariable Long id,
            @Valid @RequestBody ColisRequest request
    ) {
        return ResponseEntity.ok(colisService.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un colis")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Colis supprimé"),
            @ApiResponse(responseCode = "404", description = "Colis introuvable"),
            @ApiResponse(responseCode = "409", description = "Suppression interdite par une règle métier")
    })
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        colisService.supprimer(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut d'un colis et enregistrer une ligne de suivi")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statut mis à jour"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "404", description = "Colis introuvable"),
            @ApiResponse(responseCode = "409", description = "Transition de statut interdite")
    })
    public ResponseEntity<ColisResponse> changerStatut(
            @PathVariable Long id,
            @Valid @RequestBody StatutRequest request
    ) {
        return ResponseEntity.ok(colisService.changerStatut(id, request));
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher des colis selon plusieurs critères (paginé)")
    public ResponseEntity<Page<ColisResponse>> rechercher(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) StatutColis statut,
            @RequestParam(required = false) Long expediteurId,
            @RequestParam(required = false) Long destinataireId,
            @RequestParam(required = false) Boolean fragile,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @ParameterObject
            @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(colisService.rechercher(
                reference,
                statut,
                expediteurId,
                destinataireId,
                fragile,
                dateDebut,
                dateFin,
                pageable
        ));
    }

    @GetMapping("/non-affectes")
    @Operation(summary = "Lister les colis non encore affectés à une tournée")
    public ResponseEntity<List<ColisResponse>> listerNonAffectes() {
        return ResponseEntity.ok(colisService.listerNonAffectes());
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Lister les colis en retard")
    public ResponseEntity<List<ColisResponse>> listerEnRetard() {
        return ResponseEntity.ok(colisService.listerEnRetard());
    }

    @GetMapping("/{id}/suivis")
    @Operation(summary = "Consulter l'historique de suivi d'un colis par identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique retourné"),
            @ApiResponse(responseCode = "404", description = "Colis introuvable")
    })
    public ResponseEntity<List<SuiviColisResponse>> historiqueParColisId(@PathVariable Long id) {
        return ResponseEntity.ok(colisService.historiqueParColisId(id));
    }

    @GetMapping("/suivi/{reference}")
    @Operation(summary = "Consulter l'historique de suivi d'un colis par référence (public)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique retourné"),
            @ApiResponse(responseCode = "404", description = "Colis introuvable")
    })
    public ResponseEntity<List<SuiviColisResponse>> historiqueParReference(@PathVariable String reference) {
        return ResponseEntity.ok(colisService.historiqueParReference(reference));
    }
}
