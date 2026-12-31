package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.dto.SuiviColisResponse;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.service.IColisService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/colis")
@RequiredArgsConstructor
@Tag(name = "Colis", description = "Gestion des colis et de leur suivi")
public class ColisController {

    private final IColisService colisService;

    @PostMapping
    @Operation(summary = "Créer un colis")
    @ResponseStatus(HttpStatus.CREATED)
    public ColisResponse creer(@Valid @RequestBody ColisRequest request) {
        return colisService.creer(request);
    }

    @GetMapping
    @Operation(summary = "Lister les colis (paginé)")
    public ResponseEntity<Page<ColisResponse>> listerTous(
            @ParameterObject @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(colisService.listerTous(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un colis")
    public ResponseEntity<ColisResponse> trouverParId(@PathVariable Long id) {
        return ResponseEntity.ok(colisService.trouverParId(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un colis")
    public ResponseEntity<ColisResponse> modifier(@PathVariable Long id, @Valid @RequestBody ColisRequest request) {
        return ResponseEntity.ok(colisService.modifier(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un colis")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        colisService.supprimer(id);
    }

    @PatchMapping("/{id}/statut")
    @Operation(summary = "Changer le statut d'un colis")
    public ResponseEntity<ColisResponse> changerStatut(
            @PathVariable Long id, @Valid @RequestBody StatutRequest request
    ) {
        return ResponseEntity.ok(colisService.changerStatut(id, request));
    }

    @GetMapping("/recherche")
    @Operation(summary = "Rechercher des colis (multicritère paginé)")
    public ResponseEntity<Page<ColisResponse>> rechercher(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) StatutColis statut,
            @RequestParam(required = false) Long idExpediteur,
            @RequestParam(required = false) Long idDestinataire,
            @RequestParam(required = false) Boolean fragile,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @ParameterObject @PageableDefault(size = 20, sort = "dateCreation", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(colisService.rechercher(
                reference, statut, idExpediteur, idDestinataire, fragile, dateDebut, dateFin, pageable));
    }

    @GetMapping("/non-affectes")
    @Operation(summary = "Lister les colis non affectés à une tournée")
    public ResponseEntity<List<ColisResponse>> listerNonAffectes() {
        return ResponseEntity.ok(colisService.listerNonAffectes());
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Lister les colis en retard")
    public ResponseEntity<List<ColisResponse>> listerEnRetard() {
        return ResponseEntity.ok(colisService.listerEnRetard());
    }

    @GetMapping("/{id:\\d+}/suivis")
    @Operation(summary = "Historique de suivi par id")
    public ResponseEntity<List<SuiviColisResponse>> historiqueParColisId(@PathVariable Long id) {
        return ResponseEntity.ok(colisService.historiqueParColisId(id));
    }

    @GetMapping("/suivi/{reference}")
    @Operation(summary = "Historique de suivi par référence (public)")
    public ResponseEntity<List<SuiviColisResponse>> historiqueParReference(@PathVariable String reference) {
        return ResponseEntity.ok(colisService.historiqueParReference(reference));
    }
}
