package cm.voyagecam.reservation.infrastructure.web;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.application.ReservationApplicationService;
import cm.voyagecam.reservation.domain.model.*;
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

@WebMvcTest(value = ReservationController.class, properties = "voyagecam.feign.enabled=false")
class ReservationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ReservationApplicationService service;

    @Test
    void endpoints_reservations_billets_et_qr_fonctionnent() throws Exception {
        UUID rId = UUID.randomUUID(), bId = UUID.randomUUID(), dId = UUID.randomUUID();
        Reservation res = new Reservation(rId, dId, 4, "Paul", "699", 5000, Instant.now(), StatutReservation.EN_ATTENTE_PAIEMENT);
        Billet bil = new Billet(bId, rId, dId, 4, "Paul", "699", 5000, Instant.now(), StatutBillet.EMIS, "qr");

        when(service.creerReservation(any(), anyInt(), any(), any(), anyInt(), any())).thenReturn(res);
        when(service.confirmerApresPaiement(rId)).thenReturn(bil);
        when(service.obtenirBillet(bId)).thenReturn(bil);
        when(service.obtenirQrPng(bId)).thenReturn(new byte[]{1, 2, 3});
        when(service.annulerBillet(eq(bId), any())).thenReturn(new Billet.ResultatAnnulation(bil.avecStatut(StatutBillet.ANNULE), 4000));
        when(service.reporterBillet(eq(bId), any(), anyInt(), any(), any())).thenReturn(bil);

        mockMvc.perform(post("/api/v1/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departId\":\"" + dId + "\",\"siegeNumero\":4,\"passagerNom\":\"Paul\",\"passagerTelephone\":\"699\",\"montantFcfa\":5000,\"dateDepart\":\"2026-12-24T08:00:00Z\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/reservations/" + rId + "/confirmer")).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/billets/" + bId)).andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/billets/" + bId + "/qr")).andExpect(status().isOk()).andExpect(content().contentType(MediaType.IMAGE_PNG));
        mockMvc.perform(post("/api/v1/billets/" + bId + "/annuler")).andExpect(status().isOk()).andExpect(jsonPath("$.montantRembourse").value(4000));
        mockMvc.perform(post("/api/v1/billets/" + bId + "/reporter").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nouveauDepartId\":\"" + UUID.randomUUID() + "\",\"nouveauSiege\":9,\"nouvelleDateDepart\":\"2026-12-26T08:00:00Z\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void gere_erreurs_metier_et_validation() throws Exception {
        when(service.obtenirBillet(any())).thenThrow(new BusinessException(404, "BILLET_INTROUVABLE", "Inconnu"));
        mockMvc.perform(get("/api/v1/billets/" + UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("BILLET_INTROUVABLE"));

        mockMvc.perform(post("/api/v1/reservations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
