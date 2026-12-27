package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.dto.LivreurRequest;
import tn.fst.spring.livraisoncolis.dto.LivreurResponse;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import tn.fst.spring.livraisoncolis.repository.LivreurRepository;
import java.time.LocalDate;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class LivreurServiceImpl implements ILivreurService {

    private final LivreurRepository livreurRepository;

    @Override
    public LivreurResponse creer(LivreurRequest request) {
        verifierCinUnique(request.cin(), null);
        return enregistrer(new Livreur(), request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LivreurResponse> listerTous() {
        return livreurRepository.findAll().stream().map(LivreurResponse::depuis).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LivreurResponse trouverParId(Long id) {
        return LivreurResponse.depuis(trouver(id));
    }

    /** Sans date : livreurs marqués disponibles. Avec date : et sans tournée ce jour-là. */
    @Override
    @Transactional(readOnly = true)
    public List<LivreurResponse> disponibles(LocalDate date) {
        List<Livreur> livreurs = date == null
                ? livreurRepository.findByDisponibleTrue()
                : livreurRepository.disponiblesLe(date);
        return livreurs.stream().map(LivreurResponse::depuis).toList();
    }

    @Override
    public LivreurResponse modifier(Long id, LivreurRequest request) {
        Livreur livreur = trouver(id);
        verifierCinUnique(request.cin(), id);
        return enregistrer(livreur, request);
    }

    @Override
    public void supprimer(Long id) {
        Livreur livreur = trouver(id);
        if (!livreur.getTournees().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer un livreur qui a des tournées.");
        }
        livreurRepository.delete(livreur);
    }

    private LivreurResponse enregistrer(Livreur livreur, LivreurRequest r) {
        livreur.setNomLiv(r.nomLiv());
        livreur.setPrenomLiv(r.prenomLiv());
        livreur.setCin(r.cin());
        livreur.setTelephone(r.telephone());
        livreur.setNumeroPermis(r.numeroPermis());
        livreur.setDisponible(r.disponible());
        return LivreurResponse.depuis(livreurRepository.save(livreur));
    }

    private void verifierCinUnique(String cin, Long idCourant) {
        livreurRepository.findByCin(cin)
                .filter(autre -> !autre.getIdLivreur().equals(idCourant))
                .ifPresent(autre -> {
                    throw new RegleMetierException("Un livreur avec ce CIN existe déjà.");
                });
    }

    private Livreur trouver(Long id) {
        return livreurRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Livreur introuvable : " + id));
    }
}
