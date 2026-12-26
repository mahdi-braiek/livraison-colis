package tn.fst.spring.livraisoncolis.controller;

import tn.fst.spring.livraisoncolis.dto.FactureResponse;
import tn.fst.spring.livraisoncolis.service.IFactureService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/factures")
@RequiredArgsConstructor
public class FactureController {

    private final IFactureService factureService;

    @GetMapping
    public List<FactureResponse> retrieveAllFactures() {
        return factureService.retrieveAllFactures();
    }

    @GetMapping("/{id}")
    public FactureResponse retrieveFacture(@PathVariable Long id) {
        return factureService.retrieveFacture(id);
    }

    @PostMapping("/generer")
    @ResponseStatus(HttpStatus.CREATED)
    public FactureResponse genererFacture(
            @RequestParam Long idExpediteur,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        return factureService.genererFacture(idExpediteur, debut, fin);
    }

    @PatchMapping("/{id}/payer")
    public FactureResponse marquerPayee(@PathVariable Long id) {
        return factureService.marquerPayee(id);
    }

    @GetMapping("/impayees")
    public List<FactureResponse> facturesImpayees() {
        return factureService.facturesImpayees();
    }

    @GetMapping("/montant-impaye")
    public BigDecimal montantImpaye(@RequestParam Long idExpediteur) {
        return factureService.montantImpaye(idExpediteur);
    }
}
