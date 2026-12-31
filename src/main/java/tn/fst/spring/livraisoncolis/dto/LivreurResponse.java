package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Livreur;

public record LivreurResponse(Long idLivreur, String nomLiv, String prenomLiv, String cin,
                              String telephone, String numeroPermis, boolean disponible) {

    public static LivreurResponse from(Livreur l) {
        return new LivreurResponse(l.getIdLivreur(), l.getNomLiv(), l.getPrenomLiv(), l.getCin(),
                l.getTelephone(), l.getNumeroPermis(), l.isDisponible());
    }
}
