package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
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
    @ResponseStatus(HttpStatus.CREATED)
    public DestinataireResponse creer(@Valid @RequestBody DestinataireRequest request) {
        return destinataireService.creer(request);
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
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        destinataireService.supprimer(id);
    }
}
