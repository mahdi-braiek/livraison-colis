package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.LivreurRequest;
import tn.fst.spring.livraisoncolis.dto.LivreurResponse;

import java.time.LocalDate;
import java.util.List;

public interface ILivreurService {

    LivreurResponse creer(LivreurRequest request);

    List<LivreurResponse> listerTous();

    LivreurResponse trouverParId(Long id);

    List<LivreurResponse> disponibles(LocalDate date);

    LivreurResponse modifier(Long id, LivreurRequest request);

    void supprimer(Long id);
}
