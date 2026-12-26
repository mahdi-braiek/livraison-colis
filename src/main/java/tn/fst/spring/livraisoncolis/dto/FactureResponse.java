package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Facture;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FactureResponse(
        Long idFacture,
        String numeroFacture,
        LocalDate dateEmission,
        BigDecimal montantTotal,
        Boolean estPayee,
        Long idExpediteur,
        String raisonSociale,
        int nbColis
) {

    public static FactureResponse from(Facture facture) {
        return new FactureResponse(
                facture.getIdFacture(),
                facture.getNumeroFacture(),
                facture.getDateEmission(),
                facture.getMontantTotal(),
                facture.getEstPayee(),
                facture.getExpediteur().getIdExpediteur(),
                facture.getExpediteur().getRaisonSociale(),
                facture.getColis().size()
        );
    }
}
