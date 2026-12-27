package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TarifServiceTest {

    private TarifServiceImpl tarifService;

    @BeforeEach
    void setUp() {
        tarifService = new TarifServiceImpl(
                new BigDecimal("5.00"),
                new BigDecimal("1.50"),
                new BigDecimal("3.00")
        );
    }

    @Test
    void calculeMontantStandard() {
        assertEquals(new BigDecimal("8.00"), tarifService.calculerMontant(2.0, false));
    }

    @Test
    void calculeMontantFragileAvecArrondi() {
        assertEquals(new BigDecimal("11.50"), tarifService.calculerMontant(2.333, true));
    }

    @Test
    void refusePoidsNonPositif() {
        assertThrows(RegleMetierException.class, () -> tarifService.calculerMontant(0, false));
        assertThrows(RegleMetierException.class, () -> tarifService.calculerMontant(-1.5, true));
    }
}
