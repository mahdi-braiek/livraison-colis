package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.SuiviColis;
import tn.fst.spring.livraisoncolis.entity.StatutColis;

import java.time.LocalDateTime;

public record SuiviColisResponse(
        Long idSuivi,
        StatutColis statut,
        LocalDateTime dateEvenement,
        String lieu,
        String commentaire,
        Long idColis,
        String referenceColis
) {
    public static SuiviColisResponse depuis(SuiviColis suivi) {
        return new SuiviColisResponse(
                suivi.getIdSuivi(),
                suivi.getStatut(),
                suivi.getDateEvenement(),
                suivi.getLieu(),
                suivi.getCommentaire(),
                suivi.getColis() != null ? suivi.getColis().getIdColis() : null,
                suivi.getColis() != null ? suivi.getColis().getReferenceColis() : null
        );
    }
}
