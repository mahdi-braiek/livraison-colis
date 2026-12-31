package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.Test;
import tn.fst.spring.livraisoncolis.dto.FactureResponse;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.FactureRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FactureServiceImplTests {

    private final FactureRepository factureRepository = mock(FactureRepository.class);
    private final ExpediteurRepository expediteurRepository = mock(ExpediteurRepository.class);
    private final ColisRepository colisRepository = mock(ColisRepository.class);
    private final FactureServiceImpl service = new FactureServiceImpl(
            factureRepository,
            expediteurRepository,
            colisRepository
    );

    @Test
    void generationRefuseUnePeriodeSansColis() {
        Expediteur expediteur = new Expediteur();
        when(expediteurRepository.findById(1L)).thenReturn(Optional.of(expediteur));
        when(colisRepository.colisAFacturerParPeriode(
                eq(1L),
                eq(StatutColis.LIVRE),
                any(),
                any()
        )).thenReturn(List.of());

        assertThrows(
                RegleMetierException.class,
                () -> service.genererFacture(1L, LocalDate.now(), LocalDate.now())
        );
    }

    @Test
    void totaliseLesColisEtLesLieALaFacture() {
        Expediteur expediteur = new Expediteur();
        expediteur.setIdExpediteur(1L);
        Colis colis1 = colisLivre(expediteur, "4.50");
        Colis colis2 = colisLivre(expediteur, "7.25");
        when(expediteurRepository.findById(1L)).thenReturn(Optional.of(expediteur));
        when(colisRepository.colisAFacturerParPeriode(
                eq(1L),
                eq(StatutColis.LIVRE),
                any(),
                any()
        )).thenReturn(List.of(colis1, colis2));
        when(factureRepository.existsByNumeroFacture(anyString())).thenReturn(false);
        when(factureRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        FactureResponse response = service.genererFacture(1L, LocalDate.now(), LocalDate.now());

        assertEquals(new BigDecimal("11.75"), response.montantTotal());
        assertEquals(2, response.nbColis());
        assertEquals(StatutColis.LIVRE, colis1.getStatut());
        assertEquals(StatutColis.LIVRE, colis2.getStatut());
        assertNotNull(colis1.getFacture());
        assertNotNull(colis2.getFacture());
        assertEquals(colis1.getFacture(), colis2.getFacture());
        verify(colisRepository).saveAll(List.of(colis1, colis2));
    }

    private Colis colisLivre(Expediteur expediteur, String montant) {
        Colis colis = new Colis();
        colis.setExpediteur(expediteur);
        colis.setMontant(new BigDecimal(montant));
        colis.setStatut(StatutColis.ENREGISTRE);
        colis.setStatut(StatutColis.PRIS_EN_CHARGE);
        colis.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
        colis.setStatut(StatutColis.LIVRE);
        return colis;
    }
}
