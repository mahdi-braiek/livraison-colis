package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;

import java.time.LocalDate;
import java.util.List;

public interface ITourneeService {

    List<TourneeResponse> retrieveAllTournees();

    List<TourneeResponse> retrieveTournees(LocalDate date);

    TourneeResponse retrieveTournee(Long id);

    TourneeResponse addTournee(TourneeRequest request);

    TourneeResponse modifyTournee(Long id, TourneeRequest request);

    TourneeResponse affecterColis(Long idTournee, Long idColis);

    void retirerColis(Long idTournee, Long idColis);

    TourneeResponse demarrer(Long idTournee);

    TourneeResponse terminer(Long idTournee);

    void removeTournee(Long id);
}
