package tn.fst.spring.livraisoncolis.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.dto.StatutRequest;
import tn.fst.spring.livraisoncolis.entity.Colis;
import tn.fst.spring.livraisoncolis.entity.Destinataire;
import tn.fst.spring.livraisoncolis.entity.Expediteur;
import tn.fst.spring.livraisoncolis.entity.Facture;
import tn.fst.spring.livraisoncolis.entity.Livreur;
import tn.fst.spring.livraisoncolis.entity.SuiviColis;
import tn.fst.spring.livraisoncolis.entity.Tournee;
import tn.fst.spring.livraisoncolis.enums.StatutColis;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.repository.ColisRepository;
import tn.fst.spring.livraisoncolis.repository.DestinataireRepository;
import tn.fst.spring.livraisoncolis.repository.ExpediteurRepository;
import tn.fst.spring.livraisoncolis.repository.SuiviColisRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ColisServiceTest {

    @Mock
    private ColisRepository colisRepository;
    @Mock
    private SuiviColisRepository suiviColisRepository;
    @Mock
    private ExpediteurRepository expediteurRepository;
    @Mock
    private DestinataireRepository destinataireRepository;
    @Mock
    private ITarifService tarifService;

    @InjectMocks
    private ColisServiceImpl colisService;

    @BeforeEach
    void setUp() {
        authentifier("admin@livraison.tn", "ROLE_ADMIN");
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void authentifier(String username, String role) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username,
                "N/A",
                List.of(new SimpleGrantedAuthority(role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    private Expediteur creerExpediteur(Long id) {
        return creerExpediteur(id, "boutique@test.tn");
    }

    private Expediteur creerExpediteur(Long id, String email) {
        Expediteur exp = new Expediteur();
        exp.setIdExpediteur(id);
        exp.setRaisonSociale("Boutique Test");
        exp.setEmail(email);
        return exp;
    }

    private Destinataire creerDestinataire(Long id) {
        Destinataire dest = new Destinataire();
        dest.setIdDestinataire(id);
        dest.setPrenomDest("Amine");
        dest.setNomDest("Ben Ali");
        return dest;
    }

    private Tournee creerTourneeAvecLivreur(String cin) {
        Livreur livreur = new Livreur();
        livreur.setCin(cin);
        Tournee tournee = new Tournee();
        tournee.setLivreur(livreur);
        return tournee;
    }

    private Colis creerColisEnregistre(Long id) {
        Colis colis = new Colis();
        colis.setIdColis(id);
        colis.setReferenceColis("COL-20261223-ABCD1234");
        colis.setPoids(2.0);
        colis.setFragile(true);
        colis.setMontant(new BigDecimal("11.00"));
        colis.setDateLivraisonPrevue(LocalDate.now().plusDays(2));
        colis.setExpediteur(creerExpediteur(1L));
        colis.setDestinataire(creerDestinataire(2L));
        colis.changerStatut(StatutColis.ENREGISTRE, null, "Initial");
        return colis;
    }

    @Test
    void creerGenereReferenceCalculeMontantEtCreeSuiviInitial() {
        ColisRequest request = new ColisRequest(
                "Électronique",
                2.0,
                true,
                LocalDate.now().plusDays(3),
                1L,
                2L
        );

        when(expediteurRepository.findById(1L)).thenReturn(Optional.of(creerExpediteur(1L)));
        when(destinataireRepository.findById(2L)).thenReturn(Optional.of(creerDestinataire(2L)));
        when(colisRepository.existsByReferenceColis(anyString())).thenReturn(false);
        when(tarifService.calculerMontant(2.0, true)).thenReturn(new BigDecimal("11.00"));
        when(colisRepository.save(any(Colis.class))).thenAnswer(invocation -> {
            Colis c = invocation.getArgument(0);
            c.setIdColis(10L);
            assertEquals(1, c.getSuivis().size());
            return c;
        });

        ColisResponse response = colisService.creer(request);

        assertEquals(10L, response.id());
        assertNotNull(response.referenceColis());
        assertTrue(response.referenceColis().startsWith("COL-"));
        assertEquals(new BigDecimal("11.00"), response.montant());
        assertEquals(StatutColis.ENREGISTRE, response.statut());
        assertEquals("Amine Ben Ali", response.destinataireNomComplet());
    }

    @Test
    void creerEchoueSiExpediteurIntrouvable() {
        ColisRequest request = new ColisRequest("Test", 1.0, false, LocalDate.now().plusDays(1), 99L, 2L);
        when(expediteurRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RessourceIntrouvableException.class, () -> colisService.creer(request));
    }

    @Test
    void changerStatutValideCreeUneSeuleLigneSuiviAvecLieuEtCommentaire() {
        Colis colis = creerColisEnregistre(10L);
        when(colisRepository.findById(10L)).thenReturn(Optional.of(colis));
        when(colisRepository.save(colis)).thenReturn(colis);

        ColisResponse response = colisService.changerStatut(
                10L,
                new StatutRequest(StatutColis.PRIS_EN_CHARGE, "Dépôt Tunis", "Récupéré")
        );

        assertEquals(StatutColis.PRIS_EN_CHARGE, response.statut());
        assertEquals(2, colis.getSuivis().size());
        SuiviColis nouveauSuivi = colis.getSuivis().stream()
                .filter(s -> s.getStatut() == StatutColis.PRIS_EN_CHARGE)
                .findFirst()
                .orElseThrow();
        assertEquals("Dépôt Tunis", nouveauSuivi.getLieu());
        assertEquals("Récupéré", nouveauSuivi.getCommentaire());
    }

    @Test
    void changerStatutRefuseTransitionInvalideOuIdentique() {
        Colis colis = creerColisEnregistre(10L);
        when(colisRepository.findById(10L)).thenReturn(Optional.of(colis));

        assertThrows(
                RegleMetierException.class,
                () -> colisService.changerStatut(10L, new StatutRequest(StatutColis.LIVRE, null, null))
        );
        assertThrows(
                RegleMetierException.class,
                () -> colisService.changerStatut(10L, new StatutRequest(StatutColis.ENREGISTRE, null, null))
        );
    }

    @Test
    void supprimerAutoriseColisEnregistreLibre() {
        Colis colis = creerColisEnregistre(10L);
        when(colisRepository.findById(10L)).thenReturn(Optional.of(colis));

        colisService.supprimer(10L);

        verify(colisRepository).delete(colis);
    }

    @Test
    void supprimerRefuseColisAffecteOuFactureOuNonEnregistre() {
        Colis colisTournee = creerColisEnregistre(11L);
        colisTournee.setTournee(new Tournee());
        when(colisRepository.findById(11L)).thenReturn(Optional.of(colisTournee));
        assertThrows(RegleMetierException.class, () -> colisService.supprimer(11L));

        Colis colisFacture = creerColisEnregistre(12L);
        colisFacture.setFacture(new Facture());
        when(colisRepository.findById(12L)).thenReturn(Optional.of(colisFacture));
        assertThrows(RegleMetierException.class, () -> colisService.supprimer(12L));

        Colis colisEnTransit = creerColisEnregistre(13L);
        colisEnTransit.changerStatut(StatutColis.PRIS_EN_CHARGE, null, null);
        when(colisRepository.findById(13L)).thenReturn(Optional.of(colisEnTransit));
        assertThrows(RegleMetierException.class, () -> colisService.supprimer(13L));
    }

    @Test
    void modifierRefuseColisLivre() {
        Colis colis = creerColisEnregistre(14L);
        colis.changerStatut(StatutColis.PRIS_EN_CHARGE, null, null);
        colis.changerStatut(StatutColis.EN_COURS_DE_LIVRAISON, null, null);
        colis.changerStatut(StatutColis.LIVRE, null, null);
        when(colisRepository.findById(14L)).thenReturn(Optional.of(colis));

        ColisRequest request = new ColisRequest("Maj", 3.0, false, LocalDate.now().plusDays(1), 1L, 2L);
        assertThrows(RegleMetierException.class, () -> colisService.modifier(14L, request));
    }

    @Test
    void historiqueParReferenceRestePublicSansAuthentification() {
        SecurityContextHolder.clearContext();
        when(colisRepository.existsByReferenceColis("INCONNU")).thenReturn(false);
        assertThrows(RessourceIntrouvableException.class, () -> colisService.historiqueParReference("INCONNU"));

        when(colisRepository.existsByReferenceColis("COL-1")).thenReturn(true);
        when(suiviColisRepository.findByColisReferenceColisOrderByDateEvenementAscIdSuiviAsc("COL-1"))
                .thenReturn(List.of());
        assertTrue(colisService.historiqueParReference("COL-1").isEmpty());
    }

    @Test
    void expediteurNeVoitQueSesColis() {
        Colis monColis = creerColisEnregistre(20L);
        monColis.setExpediteur(creerExpediteur(1L, "client1@shop.tn"));
        Colis autreColis = creerColisEnregistre(21L);
        autreColis.setExpediteur(creerExpediteur(2L, "client2@shop.tn"));

        authentifier("client1@shop.tn", "ROLE_EXPEDITEUR");
        when(colisRepository.findById(20L)).thenReturn(Optional.of(monColis));
        when(colisRepository.findById(21L)).thenReturn(Optional.of(autreColis));

        assertEquals(20L, colisService.trouverParId(20L).id());
        assertThrows(AccessDeniedException.class, () -> colisService.trouverParId(21L));

        Pageable pageable = PageRequest.of(0, 10);
        when(colisRepository.findByExpediteurEmailIgnoreCase("client1@shop.tn", pageable))
                .thenReturn(Page.empty(pageable));
        colisService.listerTous(pageable);
        verify(colisRepository).findByExpediteurEmailIgnoreCase("client1@shop.tn", pageable);
    }

    @Test
    void livreurNeChangeStatutQuePourLesColisDeSaTournee() {
        Colis colisSaTournee = creerColisEnregistre(30L);
        colisSaTournee.setTournee(creerTourneeAvecLivreur("12345678"));
        Colis colisAutreTournee = creerColisEnregistre(31L);
        colisAutreTournee.setTournee(creerTourneeAvecLivreur("87654321"));
        Colis colisSansTournee = creerColisEnregistre(32L);

        authentifier("12345678", "ROLE_LIVREUR");
        when(colisRepository.findById(30L)).thenReturn(Optional.of(colisSaTournee));
        when(colisRepository.findById(31L)).thenReturn(Optional.of(colisAutreTournee));
        when(colisRepository.findById(32L)).thenReturn(Optional.of(colisSansTournee));
        when(colisRepository.save(colisSaTournee)).thenReturn(colisSaTournee);

        StatutRequest req = new StatutRequest(StatutColis.PRIS_EN_CHARGE, "Tunis", "OK");
        assertEquals(StatutColis.PRIS_EN_CHARGE, colisService.changerStatut(30L, req).statut());
        assertThrows(AccessDeniedException.class, () -> colisService.changerStatut(31L, req));
        assertThrows(AccessDeniedException.class, () -> colisService.changerStatut(32L, req));
    }
}
