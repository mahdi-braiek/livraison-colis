package tn.fst.spring.livraisoncolis.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "livraison.tarif")
public class TarifProperties {

    private BigDecimal base = new BigDecimal("5.00");
    private BigDecimal parKg = new BigDecimal("1.50");
    private BigDecimal supplementFragile = new BigDecimal("3.00");
}
