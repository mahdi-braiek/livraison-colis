package tn.fst.spring.livraisoncolis.dto;

import java.math.BigDecimal;

public record ChiffreAffaires(Long expediteurId, String raisonSociale, BigDecimal total) {
}
