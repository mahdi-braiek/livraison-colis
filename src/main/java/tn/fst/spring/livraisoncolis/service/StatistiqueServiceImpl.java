package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import tn.fst.spring.livraisoncolis.dto.ChiffreAffaires;
import tn.fst.spring.livraisoncolis.dto.PerformanceLivreur;
import tn.fst.spring.livraisoncolis.dto.StatutCompte;
import tn.fst.spring.livraisoncolis.dto.TauxLivraison;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiqueServiceImpl implements IStatistiqueService {

    private final ColisRepository colisRepository;

    @Override
    public List<StatutCompte> colisParStatut() {
        return colisRepository.compterParStatut();
    }

    /** Colis livrés / tous les colis. */
    @Override
    public TauxLivraison tauxLivraison() {
        List<StatutCompte> comptes = colisRepository.compterParStatut();
        long total = comptes.stream().mapToLong(StatutCompte::nombre).sum();
        long livres = comptes.stream()
                .filter(c -> c.statut() == StatutColis.LIVRE)
                .mapToLong(StatutCompte::nombre)
                .sum();
        double taux = total == 0 ? 0.0 : Math.round(livres * 10000.0 / total) / 100.0;
        return new TauxLivraison(total, livres, taux);
    }

    @Override
    public List<ChiffreAffaires> chiffreAffaires() {
        return colisRepository.chiffreAffairesParExpediteur();
    }

    @Override
    public List<PerformanceLivreur> performanceLivreurs() {
        return colisRepository.livraisonsParLivreur();
    }
}
