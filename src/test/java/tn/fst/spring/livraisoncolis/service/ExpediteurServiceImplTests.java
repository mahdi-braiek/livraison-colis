package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.Test;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.FactureRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExpediteurServiceImplTests {

    private final ExpediteurRepository expediteurRepository = mock(ExpediteurRepository.class);
    private final ColisRepository colisRepository = mock(ColisRepository.class);
    private final FactureRepository factureRepository = mock(FactureRepository.class);
    private final ExpediteurServiceImpl service = new ExpediteurServiceImpl(
            expediteurRepository,
            colisRepository,
            factureRepository
    );

    @Test
    void suppressionRefuseeSiDesColisExistent() {
        Expediteur expediteur = new Expediteur();
        when(expediteurRepository.findById(1L)).thenReturn(Optional.of(expediteur));
        when(colisRepository.existsByExpediteurIdExpediteur(1L)).thenReturn(true);

        assertThrows(RegleMetierException.class, () -> service.removeExpediteur(1L));
        verify(expediteurRepository, never()).delete(expediteur);
    }
}
