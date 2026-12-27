package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.enums.StatutTournee;

import java.time.LocalDate;

public record TourneeResponse(
        Long idTournee,
        LocalDate dateTournee,
        String zone,
        StatutTournee statutTournee,
        Long livreurId,
        Long vehiculeId
) {

    public static TourneeResponse depuis(Tournee tournee) {
        return new TourneeResponse(
                tournee.getIdTournee(),
                tournee.getDateTournee(),
                tournee.getZone(),
                tournee.getStatutTournee(),
                tournee.getLivreur().getIdLivreur(),
                tournee.getVehicule().getIdVehicule()
        );
    }
}
