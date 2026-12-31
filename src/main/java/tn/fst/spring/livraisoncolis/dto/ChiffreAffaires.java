package tn.fst.spring.livraisoncolis.dto;

import java.math.BigDecimal;

public record ChiffreAffaires(Long idExpediteur, String raisonSociale, BigDecimal total) {
}
