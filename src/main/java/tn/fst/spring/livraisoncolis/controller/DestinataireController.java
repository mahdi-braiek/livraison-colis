package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.net.URI;
import tn.fst.spring.livraisoncolis.dto.DestinataireRequest;
import tn.fst.spring.livraisoncolis.dto.DestinataireResponse;
import tn.fst.spring.livraisoncolis.service.IDestinataireService;

@RestController
@RequestMapping("/api/destinataires")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Destinataires")
public class DestinataireController {

    private final IDestinataireService destinataireService;

    @PostMapping
    public ResponseEntity<DestinataireResponse> creer(@Valid @RequestBody DestinataireRequest request) {
        DestinataireResponse response = destinataireService.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<DestinataireResponse> lister(@RequestParam(required = false) String nom,
                                             @RequestParam(required = false) String ville) {
        return destinataireService.lister(nom, ville);
    }

    @GetMapping("/{id}")
    public DestinataireResponse trouverParId(@PathVariable Long id) {
        return destinataireService.trouverParId(id);
    }

    @PutMapping("/{id}")
    public DestinataireResponse modifier(@PathVariable Long id, @Valid @RequestBody DestinataireRequest request) {
        return destinataireService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        destinataireService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
