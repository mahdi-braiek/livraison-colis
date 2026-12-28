package tn.fst.spring.livraisoncolis.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.enums.StatutColis;
import tn.fst.spring.livraisoncolis.exception.GestionnaireErreurs;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.service.IColisService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ColisControllerTest {

    @Mock
    private IColisService colisService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ColisController controller = new ColisController(colisService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GestionnaireErreurs())
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void creerRetourne201() throws Exception {
        ColisResponse response = new ColisResponse(
                1L, "COL-20261223-TEST1234", "Livre", 1.5, false,
                new BigDecimal("7.25"), LocalDateTime.now(), LocalDate.now().plusDays(2),
                StatutColis.ENREGISTRE, false, 1L, "Shop", 2L, "Ali Ben", null, null
        );
        when(colisService.creer(any())).thenReturn(response);

        String payload = """
                {
                  "description": "Livre",
                  "poids": 1.5,
                  "fragile": false,
                  "dateLivraisonPrevue": "%s",
                  "idExpediteur": 1,
                  "idDestinataire": 2
                }
                """.formatted(LocalDate.now().plusDays(2));

        mockMvc.perform(post("/api/colis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statut").value("ENREGISTRE"));
    }

    @Test
    void historiqueParReferenceResteDistinctDeHistoriqueParId() throws Exception {
        mockMvc.perform(get("/api/colis/suivi/suivis"))
                .andExpect(status().isOk());

        verify(colisService).historiqueParReference("suivis");
    }

    @Test
    void trouverParIdRetourne404SiAbsent() throws Exception {
        when(colisService.trouverParId(99L))
                .thenThrow(new RessourceIntrouvableException("Colis introuvable"));

        mockMvc.perform(get("/api/colis/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void trouverParIdRetourne403SiAccesRefuse() throws Exception {
        when(colisService.trouverParId(21L))
                .thenThrow(new AccessDeniedException("Accès refusé à ce colis."));

        mockMvc.perform(get("/api/colis/21"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void changerStatutRetourne409SiTransitionInterdite() throws Exception {
        when(colisService.changerStatut(eq(1L), any()))
                .thenThrow(new RegleMetierException("Transition interdite"));

        mockMvc.perform(patch("/api/colis/1/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\": \"LIVRE\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void creerRetourne400SiPoidsInvalide() throws Exception {
        String payload = """
                {
                  "poids": -2,
                  "fragile": false,
                  "dateLivraisonPrevue": "%s",
                  "idExpediteur": 1,
                  "idDestinataire": 2
                }
                """.formatted(LocalDate.now().plusDays(2));

        mockMvc.perform(post("/api/colis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("poids : Le poids du colis")));
    }
}
