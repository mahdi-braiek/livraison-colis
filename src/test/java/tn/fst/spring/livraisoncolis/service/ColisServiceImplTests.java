package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Destinataire;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.DestinataireRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.SuiviColisRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ColisServiceImplTests {

    private final ColisRepository colisRepository = mock(ColisRepository.class);
    private final SuiviColisRepository suiviColisRepository = mock(SuiviColisRepository.class);
    private final ExpediteurRepository expediteurRepository = mock(ExpediteurRepository.class);
    private final DestinataireRepository destinataireRepository = mock(DestinataireRepository.class);
    private final ITarifService tarifService = mock(ITarifService.class);
    private final ColisServiceImpl service = new ColisServiceImpl(
            colisRepository,
            suiviColisRepository,
            expediteurRepository,
            destinataireRepository,
            tarifService
    );

    @BeforeEach
    void authentifierAdministrateur() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin",
                        "test",
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );
    }

    @AfterEach
    void nettoyerContexteSecurite() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void creerInitialiseLeStatutLeSuiviEtLaReference() {
        Expediteur expediteur = new Expediteur();
        expediteur.setIdExpediteur(10L);
        Destinataire destinataire = new Destinataire();
        destinataire.setIdDestinataire(20L);
        when(expediteurRepository.findById(10L)).thenReturn(Optional.of(expediteur));
        when(destinataireRepository.findById(20L)).thenReturn(Optional.of(destinataire));
        when(colisRepository.existsByReferenceColis(anyString())).thenReturn(false);
        when(tarifService.calculerMontant(2.5, true)).thenReturn(new BigDecimal("11.75"));
        when(colisRepository.save(any(Colis.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ColisResponse response = service.creer(request(10L, 20L));

        assertEquals(StatutColis.ENREGISTRE, response.statut());
        assertTrue(Pattern.matches("COL-\\d{4}-\\d{6}", response.referenceColis()));
        verify(colisRepository).existsByReferenceColis(response.referenceColis());
        var saved = org.mockito.ArgumentCaptor.forClass(Colis.class);
        verify(colisRepository).save(saved.capture());
        assertEquals(1, saved.getValue().getSuivis().size());
        assertEquals(StatutColis.ENREGISTRE, saved.getValue().getSuivis().iterator().next().getStatut());
    }

    @Test
    void changementDeStatutInterditLeveUneRegleMetier() {
        Colis colis = colisAvecStatut(StatutColis.LIVRE);
        when(colisRepository.findById(1L)).thenReturn(Optional.of(colis));

        assertThrows(
                RegleMetierException.class,
                () -> service.changerStatut(1L, new StatutRequest(StatutColis.ENREGISTRE, null, null))
        );
        verify(colisRepository, never()).save(any(Colis.class));
    }

    @Test
    void modificationRefuseUnColisQuiNestPlusEnregistre() {
        Colis colis = colisAvecStatut(StatutColis.PRIS_EN_CHARGE);
        when(colisRepository.findById(1L)).thenReturn(Optional.of(colis));

        assertThrows(RegleMetierException.class, () -> service.modifier(1L, request(10L, 20L)));
        verify(colisRepository, never()).save(any(Colis.class));
    }

    private ColisRequest request(Long idExpediteur, Long idDestinataire) {
        return new ColisRequest(
                "Colis test",
                2.5,
                true,
                LocalDate.now().plusDays(2),
                idExpediteur,
                idDestinataire
        );
    }

    private Colis colisAvecStatut(StatutColis statut) {
        Colis colis = new Colis();
        colis.setIdColis(1L);
        colis.setExpediteur(new Expediteur());
        colis.setStatut(StatutColis.ENREGISTRE);
        if (statut == StatutColis.PRIS_EN_CHARGE) {
            colis.setStatut(statut);
        } else if (statut == StatutColis.LIVRE) {
            colis.setStatut(StatutColis.PRIS_EN_CHARGE);
            colis.setStatut(StatutColis.EN_COURS_DE_LIVRAISON);
            colis.setStatut(StatutColis.LIVRE);
        }
        return colis;
    }
}
