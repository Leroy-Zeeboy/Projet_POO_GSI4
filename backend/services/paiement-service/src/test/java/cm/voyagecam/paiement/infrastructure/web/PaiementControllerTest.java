package cm.voyagecam.paiement.infrastructure.web;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.application.PaiementApplicationService;
import cm.voyagecam.paiement.domain.model.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PaiementController.class)
class PaiementControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private PaiementApplicationService service;

    @Test
    void endpoints_paiement_remboursement_et_idempotency_header() throws Exception {
        UUID pId = UUID.randomUUID(), rId = UUID.randomUUID();
        Paiement p = new Paiement(pId, rId, 5000, ModePaiement.MTN_MOMO, StatutPaiement.REUSSI, "key-99", "MOMO-99", Instant.now());

        when(service.effectuerPaiement(eq(rId), eq(5000), eq(ModePaiement.MTN_MOMO), any(), eq("key-99"), any())).thenReturn(p);
        when(service.trouverParId(pId)).thenReturn(p);
        when(service.rembourser(pId)).thenReturn(p.rembourser());

        mockMvc.perform(post("/api/v1/paiements")
                        .header("Idempotency-Key", "key-99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reservationId\":\"" + rId + "\",\"montantFcfa\":5000,\"mode\":\"MTN_MOMO\",\"telephone\":\"677\",\"dateDepart\":\"2026-12-24T08:00:00Z\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("REUSSI"));

        mockMvc.perform(post("/api/v1/paiements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reservationId\":\"" + rId + "\",\"montantFcfa\":5000,\"mode\":\"MTN_MOMO\",\"dateDepart\":\"2026-12-24T08:00:00Z\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("IDEMPOTENCY_KEY_MANQUANTE"));

        mockMvc.perform(get("/api/v1/paiements/" + pId)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/paiements/" + pId + "/rembourser"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("REMBOURSE"));
    }

    @Test
    void retourne_404_ou_400_apiError() throws Exception {
        when(service.trouverParId(any())).thenThrow(new BusinessException(404, "PAIEMENT_INTROUVABLE", "Introuvable"));
        mockMvc.perform(get("/api/v1/paiements/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("PAIEMENT_INTROUVABLE"));
        mockMvc.perform(post("/api/v1/paiements").header("Idempotency-Key", "k")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
