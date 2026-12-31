package tn.fst.spring.livraisoncolis.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.dto.SuiviColisResponse;
import tn.fst.spring.livraisoncolis.entity.StatutColis;

import java.time.LocalDate;
import java.util.List;

public interface IColisService {

    ColisResponse creer(ColisRequest request);

    ColisResponse trouverParId(Long id);

    Page<ColisResponse> listerTous(Pageable pageable);

    ColisResponse modifier(Long id, ColisRequest request);

    ColisResponse changerStatut(Long id, StatutRequest request);

    void supprimer(Long id);

    Page<ColisResponse> rechercher(
            String reference,
            StatutColis statut,
            Long idExpediteur,
            Long idDestinataire,
            Boolean fragile,
            LocalDate dateDebut,
            LocalDate dateFin,
            Pageable pageable
    );

    List<ColisResponse> listerNonAffectes();

    List<ColisResponse> listerEnRetard();

    List<SuiviColisResponse> historiqueParColisId(Long colisId);

    List<SuiviColisResponse> historiqueParReference(String reference);
}
