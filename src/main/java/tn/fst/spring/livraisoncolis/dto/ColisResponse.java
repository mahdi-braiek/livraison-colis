package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.enums.StatutColis;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ColisResponse(
        Long id,
        String referenceColis,
        String description,
        double poids,
        boolean fragile,
        BigDecimal montant,
        LocalDateTime dateCreation,
        LocalDate dateLivraisonPrevue,
        StatutColis statut,
        boolean enRetard,
        Long expediteurId,
        String expediteurRaisonSociale,
        Long destinataireId,
        String destinataireNomComplet,
        Long tourneeId,
        Long factureId
) {
    public static ColisResponse depuis(Colis colis) {
        return new ColisResponse(
                colis.getIdColis(),
                colis.getReferenceColis(),
                colis.getDescription(),
                colis.getPoids(),
                colis.isFragile(),
                colis.getMontant(),
                colis.getDateCreation(),
                colis.getDateLivraisonPrevue(),
                colis.getStatut(),
                colis.estEnRetard(),
                colis.getExpediteur() != null ? colis.getExpediteur().getIdExpediteur() : null,
                colis.getExpediteur() != null ? colis.getExpediteur().getRaisonSociale() : null,
                colis.getDestinataire() != null ? colis.getDestinataire().getIdDestinataire() : null,
                colis.getDestinataire() != null
                        ? colis.getDestinataire().getPrenomDest() + " " + colis.getDestinataire().getNomDest()
                        : null,
                colis.getTournee() != null ? colis.getTournee().getIdTournee() : null,
                colis.getFacture() != null ? colis.getFacture().getIdFacture() : null
        );
    }
}
