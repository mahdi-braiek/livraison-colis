package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.enums.StatutColis;

public record StatutCompte(StatutColis statut, long nombre) {
}
