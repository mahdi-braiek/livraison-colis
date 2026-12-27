package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.TourneeRequest;
import tn.fst.spring.livraisoncolis.dto.TourneeResponse;

import java.util.List;

public interface ITourneeService {

    List<TourneeResponse> retrieveAllTournees();

    TourneeResponse retrieveTournee(Long id);

    TourneeResponse addTournee(TourneeRequest request);

    TourneeResponse modifyTournee(Long id, TourneeRequest request);

    void removeTournee(Long id);
}
