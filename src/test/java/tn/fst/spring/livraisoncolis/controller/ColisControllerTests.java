package tn.fst.spring.livraisoncolis.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.Import;
import tn.fst.spring.livraisoncolis.dto.ColisRequest;
import tn.fst.spring.livraisoncolis.dto.ColisResponse;
import tn.fst.spring.livraisoncolis.entity.StatutColis;
import tn.fst.spring.livraisoncolis.exception.GestionnaireErreurs;
import tn.fst.spring.livraisoncolis.exception.RegleMetierException;
import tn.fst.spring.livraisoncolis.exception.RessourceIntrouvableException;
import tn.fst.spring.livraisoncolis.service.IColisService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ColisController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GestionnaireErreurs.class)
class ColisControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IColisService colisService;

    @Test
    void creationRepond201() throws Exception {
        when(colisService.creer(any(ColisRequest.class))).thenReturn(response());

        mockMvc.perform(post("/api/colis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idColis").value(7));
    }

    @Test
    void poidsNegatifRepond400() throws Exception {
        mockMvc.perform(post("/api/colis")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest().replace("\"poids\":2.5", "\"poids\":-2.5")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void colisInconnuRepond404() throws Exception {
        when(colisService.trouverParId(999L))
                .thenThrow(new RessourceIntrouvableException("Colis introuvable"));

        mockMvc.perform(get("/api/colis/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void transitionInterditeRepond409() throws Exception {
        when(colisService.changerStatut(eq(7L), any()))
                .thenThrow(new RegleMetierException("Transition interdite"));

        mockMvc.perform(patch("/api/colis/7/statut")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"statut\":\"ENREGISTRE\",\"lieu\":\"Tunis\",\"commentaire\":\"test\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private String validRequest() {
        return String.format(
                "{\"description\":\"Colis MockMvc\",\"poids\":2.5,\"fragile\":true,"
                        + "\"dateLivraisonPrevue\":\"%s\",\"idExpediteur\":10,\"idDestinataire\":20}",
                LocalDate.now().plusDays(2)
        );
    }

    private ColisResponse response() {
        return new ColisResponse(
                7L,
                "COL-2026-123456",
                "Colis MockMvc",
                2.5,
                true,
                new BigDecimal("11.75"),
                LocalDateTime.now(),
                LocalDate.now().plusDays(2),
                StatutColis.ENREGISTRE,
                false,
                10L,
                "Expéditeur test",
                20L,
                "Destinataire test",
                null,
                null
        );
    }
}
