package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.ExpediteurRequest;
import tn.fst.spring.livraisoncolis.dto.ExpediteurResponse;
import tn.fst.spring.livraisoncolis.dto.FactureResponse;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.FactureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class ExpediteurServiceImpl implements IExpediteurService {

    private final ExpediteurRepository expediteurRepository;
    private final ColisRepository colisRepository;
    private final FactureRepository factureRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ExpediteurResponse> retrieveAllExpediteurs() {
        return expediteurRepository.findAll().stream().map(ExpediteurResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpediteurResponse> retrieveAllExpediteurs(String ville) {
        return ville == null ? retrieveAllExpediteurs() : expediteursParVille(ville);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpediteurResponse retrieveExpediteur(Long id) {
        return ExpediteurResponse.from(trouverExpediteur(id));
    }

    @Override
    public ExpediteurResponse addExpediteur(ExpediteurRequest request) {
        if (expediteurRepository.findByEmail(request.email()).isPresent()) {
            throw new RegleMetierException("Un expéditeur avec cet email existe déjà.");
        }

        Expediteur expediteur = new Expediteur();
        renseignerExpediteur(expediteur, request);
        expediteur.setDateInscription(LocalDate.now());
        Expediteur enregistre = expediteurRepository.save(expediteur);
        log.info("Expéditeur créé : {}", enregistre.getIdExpediteur());
        return ExpediteurResponse.from(enregistre);
    }

    @Override
    public ExpediteurResponse modifyExpediteur(Long id, ExpediteurRequest request) {
        Expediteur expediteur = trouverExpediteur(id);
        expediteurRepository.findByEmail(request.email()).ifPresent(existant -> {
            if (!existant.getIdExpediteur().equals(id)) {
                throw new RegleMetierException("Un autre expéditeur utilise déjà cet email.");
            }
        });

        renseignerExpediteur(expediteur, request);
        return ExpediteurResponse.from(expediteurRepository.save(expediteur));
    }

    @Override
    public void removeExpediteur(Long id) {
        Expediteur expediteur = trouverExpediteur(id);
        if (colisRepository.existsByExpediteurIdExpediteur(id)
                || factureRepository.existsByExpediteurIdExpediteur(id)) {
            throw new RegleMetierException("Impossible de supprimer un expéditeur associé à des colis ou factures.");
        }
        expediteurRepository.delete(expediteur);
        log.info("Expéditeur supprimé : {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpediteurResponse> rechercherParRaisonSociale(String motif) {
        return expediteurRepository.findByRaisonSocialeContainingIgnoreCase(motif)
                .stream().map(ExpediteurResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpediteurResponse> expediteursParVille(String ville) {
        return expediteurRepository.findByVille(ville).stream().map(ExpediteurResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpediteurResponse> expediteursSansColis() {
        return expediteurRepository.expediteursSansColis().stream().map(ExpediteurResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ColisResponse> colisDeLExpediteur(Long id) {
        trouverExpediteur(id);
        return colisRepository.findByExpediteurIdExpediteur(id)
                .stream().map(ColisResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<FactureResponse> facturesDeLExpediteur(Long id) {
        trouverExpediteur(id);
        return factureRepository.findByExpediteurIdExpediteur(id)
                .stream().map(FactureResponse::from).toList();
    }

    private Expediteur trouverExpediteur(Long id) {
        return expediteurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException(
                        "Expéditeur introuvable avec l'identifiant " + id
                ));
    }

    private void renseignerExpediteur(Expediteur expediteur, ExpediteurRequest request) {
        expediteur.setRaisonSociale(request.raisonSociale());
        expediteur.setEmail(request.email());
        expediteur.setTelephone(request.telephone());
        expediteur.setAdresse(request.adresse());
        expediteur.setVille(request.ville());
    }
}
