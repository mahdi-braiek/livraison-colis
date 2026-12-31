package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.entity.StatutTournee;

import java.time.LocalDate;

public record TourneeResponse(
        Long idTournee,
        LocalDate dateTournee,
        String zone,
        StatutTournee statutTournee,
        Long idLivreur,
        Long idVehicule
) {

    public static TourneeResponse from(Tournee tournee) {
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
