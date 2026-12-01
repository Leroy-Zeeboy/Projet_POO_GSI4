package cm.voyagecam.trajet.infrastructure.web;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.trajet.application.TrajetApplicationService;
import cm.voyagecam.trajet.domain.model.Depart;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TrajetController.class)
class TrajetControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private TrajetApplicationService service;

    @Test
    void endpoints_departs_et_blocage_repondent_correctement() throws Exception {
        UUID dId = UUID.randomUUID(), lId = UUID.randomUUID(), rId = UUID.randomUUID();
        Depart d = new Depart(dId, lId, "Yaoundé", "Douala", Instant.now().plusSeconds(7200), "VIP", 70, 70, 8000, 0L);

        when(service.creerDepart(any(), any(), any(), any(), any(), anyInt(), anyInt())).thenReturn(d);
        when(service.rechercherDeparts("Yaoundé", "Douala")).thenReturn(List.of(d));
        when(service.bloquerSiege(eq(dId), eq(12), eq(rId), any())).thenReturn(Instant.now().plusSeconds(600));

        mockMvc.perform(post("/api/v1/departs").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ligneId\":\"" + lId + "\",\"villeDepart\":\"Yaoundé\",\"villeArrivee\":\"Douala\",\"dateDepart\":\"2026-12-24T08:00:00Z\",\"classeBus\":\"VIP\",\"nombreSieges\":70,\"prixFcfa\":8000}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/departs?villeDepart=Yaoundé&villeArrivee=Douala"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].villeDepart").value("Yaoundé"));

        mockMvc.perform(post("/api/v1/departs/" + dId + "/sieges/12/bloquer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reservationId\":\"" + rId + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.siegeNumero").value(12));

        mockMvc.perform(post("/api/v1/departs/" + dId + "/sieges/12/confirmer"))
                .andExpect(status().isNoContent());
    }

    @Test
    void retourne_409_apiError_si_depart_ferme_ou_validation_ko() throws Exception {
        when(service.bloquerSiege(any(), anyInt(), any(), any()))
                .thenThrow(new BusinessException(409, "DEPART_FERME", "Fermé 30 min avant"));

        mockMvc.perform(post("/api/v1/departs/" + UUID.randomUUID() + "/sieges/1/bloquer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reservationId\":\"" + UUID.randomUUID() + "\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DEPART_FERME"));

        mockMvc.perform(post("/api/v1/departs/" + UUID.randomUUID() + "/sieges/1/bloquer")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
