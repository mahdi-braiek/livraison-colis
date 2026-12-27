package tn.fst.spring.livraisoncolis.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;
import tn.fst.spring.livraisoncolis.configuration.TarifProperties;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
@RequiredArgsConstructor
public class TarifServiceImpl implements ITarifService {

    private final TarifProperties tarifProperties;

    @Override
    public BigDecimal calculerMontant(double poids, boolean fragile) {
        if (!Double.isFinite(poids) || poids <= 0) {
            throw new RegleMetierException("Le poids du colis doit être strictement positif.");
        }

        BigDecimal total = tarifProperties.getBase()
                .add(tarifProperties.getParKg().multiply(BigDecimal.valueOf(poids)));
        if (fragile) {
            total = total.add(tarifProperties.getSupplementFragile());
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
