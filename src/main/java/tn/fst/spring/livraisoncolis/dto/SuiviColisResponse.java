package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.SuiviColis;
import tn.fst.spring.livraisoncolis.enums.StatutColis;

import java.time.LocalDateTime;

public record SuiviColisResponse(
        Long id,
        StatutColis statut,
        LocalDateTime dateEvenement,
        String lieu,
        String commentaire,
        Long colisId,
        String referenceColis
) {
    public static SuiviColisResponse depuis(SuiviColis suivi) {
        return new SuiviColisResponse(
                suivi.getId(),
                suivi.getStatut(),
                suivi.getDateEvenement(),
                suivi.getLieu(),
                suivi.getCommentaire(),
                suivi.getColis() != null ? suivi.getColis().getId() : null,
                suivi.getColis() != null ? suivi.getColis().getReferenceColis() : null
        );
    }
}
