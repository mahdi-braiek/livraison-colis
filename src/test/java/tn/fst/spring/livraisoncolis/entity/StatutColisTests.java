package tn.fst.spring.livraisoncolis.entity;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatutColisTests {

    @Test
    void accepteToutesLesTransitionsAutoriseesEtRefuseLesAutres() {
        Map<StatutColis, Set<StatutColis>> transitions = Map.of(
                StatutColis.ENREGISTRE, Set.of(StatutColis.PRIS_EN_CHARGE),
                StatutColis.PRIS_EN_CHARGE, Set.of(
                        StatutColis.EN_TRANSIT,
                        StatutColis.EN_COURS_DE_LIVRAISON
                ),
                StatutColis.EN_TRANSIT, Set.of(StatutColis.EN_COURS_DE_LIVRAISON),
                StatutColis.EN_COURS_DE_LIVRAISON, Set.of(
                        StatutColis.LIVRE,
                        StatutColis.ECHEC_LIVRAISON
                ),
                StatutColis.ECHEC_LIVRAISON, Set.of(
                        StatutColis.EN_COURS_DE_LIVRAISON,
                        StatutColis.RETOURNE
                ),
                StatutColis.LIVRE, Set.of(),
                StatutColis.RETOURNE, Set.of()
        );

        for (StatutColis statut : StatutColis.values()) {
            for (StatutColis cible : StatutColis.values()) {
                assertEquals(
                        transitions.get(statut).contains(cible),
                        statut.peutPasserA(cible),
                        statut + " -> " + cible
                );
            }
        }
    }
}
