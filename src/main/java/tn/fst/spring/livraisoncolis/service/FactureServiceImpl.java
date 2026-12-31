package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.FactureResponse;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.entity.Facture;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class FactureServiceImpl implements IFactureService {

    private final FactureRepository factureRepository;
    private final ExpediteurRepository expediteurRepository;
    private final ColisRepository colisRepository;

    @Override
    @Transactional(readOnly = true)
    public List<FactureResponse> retrieveAllFactures() {
        return factureRepository.findAll().stream().map(FactureResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public FactureResponse retrieveFacture(Long id) {
        return FactureResponse.from(trouverFacture(id));
    }

    @Override
    public FactureResponse genererFacture(Long idExpediteur, LocalDate debut, LocalDate fin) {
        if (debut.isAfter(fin)) {
            throw new RegleMetierException("La date de début doit être antérieure ou égale à la date de fin.");
        }
        Expediteur expediteur = expediteurRepository.findById(idExpediteur)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Expéditeur introuvable avec l'identifiant " + idExpediteur
                ));
        List<Colis> colis = colisRepository.colisAFacturerParPeriode(
                idExpediteur,
                StatutColis.LIVRE,
                debut.atStartOfDay(),
                fin.plusDays(1).atStartOfDay()
        );
        if (colis.isEmpty()) {
            throw new RegleMetierException("Aucun colis livré à facturer pour cette période.");
        }

        BigDecimal montantTotal = colis.stream()
                .map(Colis::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Facture facture = new Facture();
        facture.setNumeroFacture(genererNumeroFacture());
        facture.setDateEmission(LocalDate.now());
        facture.setMontantTotal(montantTotal);
        facture.setEstPayee(false);
        facture.setExpediteur(expediteur);

        Facture enregistree = factureRepository.save(facture);
        colis.forEach(enregistree::ajouterColis);
        colisRepository.saveAll(colis);
        return FactureResponse.from(enregistree);
    }

    @Override
    public FactureResponse marquerPayee(Long id) {
        Facture facture = trouverFacture(id);
        if (Boolean.TRUE.equals(facture.getEstPayee())) {
            throw new RegleMetierException("Facture déjà payée");
        }
        facture.setEstPayee(true);
        return FactureResponse.from(factureRepository.save(facture));
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactureResponse> facturesImpayees() {
        return factureRepository.findByEstPayeeFalse().stream().map(FactureResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal montantImpaye(Long idExpediteur) {
        expediteurRepository.findById(idExpediteur)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Expéditeur introuvable avec l'identifiant " + idExpediteur
                ));
        BigDecimal montant = factureRepository.montantImpaye(idExpediteur);
        return montant == null ? BigDecimal.ZERO : montant;
    }

    private Facture trouverFacture(Long id) {
        return factureRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Facture introuvable avec l'identifiant " + id
                ));
    }

    private String genererNumeroFacture() {
        String numero;
        do {
            numero = "FAC-" + LocalDate.now().getYear() + "-"
                    + ThreadLocalRandom.current().nextInt(100_000, 1_000_000);
        } while (factureRepository.existsByNumeroFacture(numero));
        return numero;
    }
}
