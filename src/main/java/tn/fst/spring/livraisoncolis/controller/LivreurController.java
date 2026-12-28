package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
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
    @ResponseStatus(HttpStatus.CREATED)
    public LivreurResponse creer(@Valid @RequestBody LivreurRequest request) {
        return livreurService.creer(request);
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
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        livreurService.supprimer(id);
    }
}
