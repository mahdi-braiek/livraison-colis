package tn.fst.spring.livraisoncolis.service;

import tn.fst.spring.livraisoncolis.dto.FactureResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IFactureService {

    List<FactureResponse> retrieveAllFactures();

    FactureResponse retrieveFacture(Long id);

    FactureResponse genererFacture(Long idExpediteur, LocalDate debut, LocalDate fin);

    FactureResponse marquerPayee(Long id);

    List<FactureResponse> facturesImpayees();

    BigDecimal montantImpaye(Long idExpediteur);
}
