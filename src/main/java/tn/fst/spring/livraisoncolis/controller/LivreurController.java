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
import tn.fst.spring.livraisoncolis.dto.LivreurRequest;
import tn.fst.spring.livraisoncolis.dto.LivreurResponse;
import tn.fst.spring.livraisoncolis.service.ILivreurService;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/livreurs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Livreurs")
public class LivreurController {

    private final ILivreurService livreurService;

    @PostMapping
    public ResponseEntity<LivreurResponse> creer(@Valid @RequestBody LivreurRequest request) {
        LivreurResponse response = livreurService.creer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public List<LivreurResponse> listerTous() {
        return livreurService.listerTous();
    }

    @GetMapping("/disponibles")
    public List<LivreurResponse> disponibles(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return livreurService.disponibles(date);
    }

    @GetMapping("/{id}")
    public LivreurResponse trouverParId(@PathVariable Long id) {
        return livreurService.trouverParId(id);
    }

    @PutMapping("/{id}")
    public LivreurResponse modifier(@PathVariable Long id, @Valid @RequestBody LivreurRequest request) {
        return livreurService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        livreurService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
