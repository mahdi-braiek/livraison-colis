package tn.fst.spring.livraisoncolis.controller;

import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.ExpediteurRequest;
import tn.fst.spring.livraisoncolis.dto.ExpediteurResponse;
import tn.fst.spring.livraisoncolis.dto.FactureResponse;
import tn.fst.spring.livraisoncolis.service.IExpediteurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/expediteurs")
@RequiredArgsConstructor
public class ExpediteurController {

    private final IExpediteurService expediteurService;

    @GetMapping
    public List<ExpediteurResponse> retrieveAllExpediteurs(
            @RequestParam(required = false) String ville
    ) {
        return ville == null ? expediteurService.retrieveAllExpediteurs()
                : expediteurService.expediteursParVille(ville);
    }

    @GetMapping("/{id}")
    public ExpediteurResponse retrieveExpediteur(@PathVariable Long id) {
        return expediteurService.retrieveExpediteur(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpediteurResponse addExpediteur(@Valid @RequestBody ExpediteurRequest request) {
        return expediteurService.addExpediteur(request);
    }

    @PutMapping("/{id}")
    public ExpediteurResponse modifyExpediteur(
            @PathVariable Long id,
            @Valid @RequestBody ExpediteurRequest request
    ) {
        return expediteurService.modifyExpediteur(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeExpediteur(@PathVariable Long id) {
        expediteurService.removeExpediteur(id);
    }

    @GetMapping("/recherche")
    public List<ExpediteurResponse> rechercherParRaisonSociale(@RequestParam String motif) {
        return expediteurService.rechercherParRaisonSociale(motif);
    }

    @GetMapping("/sans-colis")
    public List<ExpediteurResponse> expediteursSansColis() {
        return expediteurService.expediteursSansColis();
    }

    @GetMapping("/{id}/colis")
    public List<ColisResponse> colisDeLExpediteur(@PathVariable Long id) {
        return expediteurService.colisDeLExpediteur(id);
    }

    @GetMapping("/{id}/factures")
    public List<FactureResponse> facturesDeLExpediteur(@PathVariable Long id) {
        return expediteurService.facturesDeLExpediteur(id);
    }
}
