package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.ExpediteurRequest;
import tn.fst.spring.livraisoncolis.dto.ExpediteurResponse;
import tn.fst.spring.livraisoncolis.dto.FactureResponse;

import java.util.List;

public interface IExpediteurService {

    List<ExpediteurResponse> retrieveAllExpediteurs();

    List<ExpediteurResponse> retrieveAllExpediteurs(String ville);

    ExpediteurResponse retrieveExpediteur(Long id);

    ExpediteurResponse addExpediteur(ExpediteurRequest request);

    ExpediteurResponse modifyExpediteur(Long id, ExpediteurRequest request);

    void removeExpediteur(Long id);

    List<ExpediteurResponse> rechercherParRaisonSociale(String motif);

    List<ExpediteurResponse> expediteursParVille(String ville);

    List<ExpediteurResponse> expediteursSansColis();

    List<ColisResponse> colisDeLExpediteur(Long id);

    List<FactureResponse> facturesDeLExpediteur(Long id);
}
