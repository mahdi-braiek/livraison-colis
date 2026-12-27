package tn.fst.spring.livraisoncolis.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import tn.fst.spring.livraisoncolis.dto.ChiffreAffaires;
import tn.fst.spring.livraisoncolis.dto.PerformanceLivreur;
import tn.fst.spring.livraisoncolis.dto.StatutCompte;
import tn.fst.spring.livraisoncolis.dto.TauxLivraison;
import tn.fst.spring.livraisoncolis.service.IStatistiqueService;

@RestController
@RequestMapping("/api/statistiques")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Statistiques")
public class StatistiqueController {

    private final IStatistiqueService statistiqueService;

    @GetMapping("/colis-par-statut")
    public List<StatutCompte> colisParStatut() {
        return statistiqueService.colisParStatut();
    }

    @GetMapping("/taux-livraison")
    public TauxLivraison tauxLivraison() {
        return statistiqueService.tauxLivraison();
    }

    @GetMapping("/chiffre-affaires")
    public List<ChiffreAffaires> chiffreAffaires() {
        return statistiqueService.chiffreAffaires();
    }

    @GetMapping("/performance-livreurs")
    public List<PerformanceLivreur> performanceLivreurs() {
        return statistiqueService.performanceLivreurs();
    }
}
