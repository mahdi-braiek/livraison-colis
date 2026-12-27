package tn.fst.spring.livraisoncolis.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class TarifServiceImpl implements ITarifService {

    // Tarifs provisoires à valider avec l'encadrant : 5,00 / 1,50 / 3,00
    private final BigDecimal tarifBase;
    private final BigDecimal tarifParKg;
    private final BigDecimal supplementFragile;

    public TarifServiceImpl(
            @Value("${livraison.tarif.base:5.00}") BigDecimal tarifBase,
            @Value("${livraison.tarif.par-kg:1.50}") BigDecimal tarifParKg,
            @Value("${livraison.tarif.supplement-fragile:3.00}") BigDecimal supplementFragile
    ) {
        this.tarifBase = tarifBase;
        this.tarifParKg = tarifParKg;
        this.supplementFragile = supplementFragile;
    }

    @Override
    public BigDecimal calculerMontant(double poids, boolean fragile) {
        if (!Double.isFinite(poids) || poids <= 0) {
            throw new RegleMetierException("Le poids du colis doit être strictement positif.");
        }

        BigDecimal total = tarifBase.add(tarifParKg.multiply(BigDecimal.valueOf(poids)));
        if (fragile) {
            total = total.add(supplementFragile);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
