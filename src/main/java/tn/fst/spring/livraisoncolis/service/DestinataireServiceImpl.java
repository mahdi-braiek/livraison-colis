package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.dto.DestinataireRequest;
import tn.fst.spring.livraisoncolis.dto.DestinataireResponse;
import tn.fst.spring.livraisoncolis.entity.Destinataire;
import tn.fst.spring.livraisoncolis.repository.DestinataireRepository;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class DestinataireServiceImpl implements IDestinataireService {

    private final DestinataireRepository destinataireRepository;

    @Override
    public DestinataireResponse creer(DestinataireRequest request) {
        return enregistrer(new Destinataire(), request);
    }

    /** Filtre par nom, sinon par ville, sinon tout. */
    @Override
    @Transactional(readOnly = true)
    public List<DestinataireResponse> lister(String nom, String ville) {
        List<Destinataire> resultats;
        if (nom != null) {
            resultats = destinataireRepository.findByNomDestContainingIgnoreCase(nom);
        } else if (ville != null) {
            resultats = destinataireRepository.findByVille(ville);
        } else {
            resultats = destinataireRepository.findAll();
        }
        return resultats.stream().map(DestinataireResponse::depuis).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DestinataireResponse trouverParId(Long id) {
        return DestinataireResponse.depuis(trouver(id));
    }

    @Override
    public DestinataireResponse modifier(Long id, DestinataireRequest request) {
        return enregistrer(trouver(id), request);
    }

    @Override
    public void supprimer(Long id) {
        Destinataire destinataire = trouver(id);
        if (!destinataire.getColis().isEmpty()) {
            throw new RegleMetierException("Impossible de supprimer un destinataire qui a des colis.");
        }
        destinataireRepository.delete(destinataire);
    }

    private DestinataireResponse enregistrer(Destinataire d, DestinataireRequest r) {
        d.setNomDest(r.nomDest());
        d.setPrenomDest(r.prenomDest());
        d.setTelephone(r.telephone());
        d.setAdresse(r.adresse());
        d.setVille(r.ville());
        d.setCodePostal(r.codePostal());
        return DestinataireResponse.depuis(destinataireRepository.save(d));
    }

    private Destinataire trouver(Long id) {
        return destinataireRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Destinataire introuvable : " + id));
    }
}
