package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Expediteur;

import java.time.LocalDate;

public record ExpediteurResponse(
        Long idExpediteur,
        String raisonSociale,
        String email,
        String telephone,
        String adresse,
        String ville,
        LocalDate dateInscription
) {

    public static ExpediteurResponse from(Expediteur expediteur) {
        return new ExpediteurResponse(
                expediteur.getIdExpediteur(),
                expediteur.getRaisonSociale(),
                expediteur.getEmail(),
                expediteur.getTelephone(),
                expediteur.getAdresse(),
                expediteur.getVille(),
                expediteur.getDateInscription()
        );
    }
}
