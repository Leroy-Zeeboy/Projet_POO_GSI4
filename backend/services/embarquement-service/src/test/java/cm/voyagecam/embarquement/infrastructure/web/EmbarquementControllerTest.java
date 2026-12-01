package cm.voyagecam.embarquement.infrastructure.web;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.embarquement.application.EmbarquementApplicationService;
import cm.voyagecam.embarquement.domain.model.*;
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

@WebMvcTest(EmbarquementController.class)
class EmbarquementControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private EmbarquementApplicationService service;

    @Test
    void endpoints_embarquement_sync_et_manifeste_fonctionnent() throws Exception {
        UUID dId = UUID.randomUUID(), bId = UUID.randomUUID();
        BilletAutorise b = new BilletAutorise(bId, dId, 1, "Jean", "qr", false);
        EmbarquementPassager p = new EmbarquementPassager(UUID.randomUUID(), dId, bId, 1, "Jean", "CNI1", "699", Instant.now());
        Manifeste m = new Manifeste(dId, true, Instant.now(), List.of(p));

        when(service.listerBilletsHorsLigne(dId)).thenReturn(List.of(b));
        when(service.embarquerParQr(eq(dId), eq("qr"), any(), any(), any())).thenReturn(p);
        when(service.cloturerManifeste(dId)).thenReturn(m);
        when(service.consulterManifeste(dId)).thenReturn(m);

        mockMvc.perform(get("/api/v1/embarquements/departs/" + dId + "/billets-valides")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/embarquements/scans").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departId\":\"" + dId + "\",\"qrCode\":\"qr\",\"numeroCni\":\"CNI1\",\"contactUrgence\":\"699\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/embarquements/sync").contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"departId\":\"" + dId + "\",\"qrCode\":\"qr\",\"numeroCni\":\"CNI1\",\"contactUrgence\":\"699\"}]"))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/manifestes/" + dId + "/cloturer")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/manifestes/" + dId)).andExpect(status().isOk());
    }

    @Test
    void retourne_409_apiError_si_manifeste_incomplet_ou_requete_invalide() throws Exception {
        when(service.cloturerManifeste(any()))
                .thenThrow(new BusinessException(409, "MANIFESTE_INCOMPLET", "CNI manquante"));
        mockMvc.perform(post("/api/v1/manifestes/" + UUID.randomUUID() + "/cloturer"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("MANIFESTE_INCOMPLET"));
        mockMvc.perform(post("/api/v1/embarquements/scans").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
