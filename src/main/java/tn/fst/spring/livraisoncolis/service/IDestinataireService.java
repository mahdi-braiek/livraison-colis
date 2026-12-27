package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.DestinataireRequest;
import tn.fst.spring.livraisoncolis.dto.DestinataireResponse;

import java.util.List;

public interface IDestinataireService {

    DestinataireResponse creer(DestinataireRequest request);

    List<DestinataireResponse> lister(String nom, String ville);

    DestinataireResponse trouverParId(Long id);

    DestinataireResponse modifier(Long id, DestinataireRequest request);

    void supprimer(Long id);
}
