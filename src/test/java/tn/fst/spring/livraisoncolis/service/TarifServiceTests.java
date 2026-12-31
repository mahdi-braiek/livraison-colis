package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.Test;
import tn.fst.spring.livraisoncolis.configuration.TarifProperties;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TarifServiceTests {

    private final ITarifService tarifService = new TarifServiceImpl(new TarifProperties());

    @Test
    void calculeLeTarifAvecEtSansSupplementFragile() {
        assertEquals(new BigDecimal("11.75"), tarifService.calculerMontant(2.5, true));
        assertEquals(new BigDecimal("8.75"), tarifService.calculerMontant(2.5, false));
    }

    @Test
    void refuseUnPoidsInvalide() {
        for (double poids : new double[]{0, -1, Double.NaN, Double.POSITIVE_INFINITY}) {
            assertThrows(RegleMetierException.class, () -> tarifService.calculerMontant(poids, false));
        }
    }
}
