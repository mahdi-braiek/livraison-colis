package tn.fst.spring.livraisoncolis.dto;

import tn.fst.spring.livraisoncolis.entity.Destinataire;

public record DestinataireResponse(Long id, String nomDest, String prenomDest, String telephone,
                                   String adresse, String ville, String codePostal) {

    public static DestinataireResponse depuis(Destinataire d) {
        return new DestinataireResponse(d.getIdDestinataire(), d.getNomDest(), d.getPrenomDest(), d.getTelephone(),
                d.getAdresse(), d.getVille(), d.getCodePostal());
    }
}
