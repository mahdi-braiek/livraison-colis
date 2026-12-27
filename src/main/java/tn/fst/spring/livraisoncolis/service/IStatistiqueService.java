package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.ChiffreAffaires;
import tn.fst.spring.livraisoncolis.dto.PerformanceLivreur;
import tn.fst.spring.livraisoncolis.dto.StatutCompte;
import tn.fst.spring.livraisoncolis.dto.TauxLivraison;

import java.util.List;

public interface IStatistiqueService {

    List<StatutCompte> colisParStatut();

    TauxLivraison tauxLivraison();

    List<ChiffreAffaires> chiffreAffaires();

    List<PerformanceLivreur> performanceLivreurs();
}
