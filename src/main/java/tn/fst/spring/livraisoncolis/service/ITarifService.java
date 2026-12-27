package tn.fst.spring.livraisoncolis.service;

import java.math.BigDecimal;

public interface ITarifService {

    BigDecimal calculerMontant(double poids, boolean fragile);
}
