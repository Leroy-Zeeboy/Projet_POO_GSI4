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

@WebMvcTest(ReservationController.class)
class ReservationControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ReservationApplicationService service;

    @Test
    void endpoints_reservation_et_billets_repondent_correctement() throws Exception {
        UUID rId = UUID.randomUUID(), dId = UUID.randomUUID(), pId = UUID.randomUUID(), bId = UUID.randomUUID();
        Reservation r = new Reservation(rId, dId, 5, pId, "Luc", 5000, StatutReservation.EN_ATTENTE_PAIEMENT, Instant.now(), Instant.now());
        Billet b = new Billet(bId, rId, dId, 5, "Luc", Instant.now().plusSeconds(36000), StatutBillet.EMIS, "qr-hmac");

        when(service.creerReservation(dId, 5, pId, "Luc", 5000)).thenReturn(r);
        when(service.trouverReservation(rId)).thenReturn(r);
        when(service.confirmerApresPaiement(eq(rId), any())).thenReturn(b);
        when(service.annulerBillet(eq(bId), any())).thenReturn(b);
        when(service.reporterBillet(eq(bId), any())).thenReturn(b);

        mockMvc.perform(post("/api/v1/reservations").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"departId\":\"" + dId + "\",\"siegeNumero\":5,\"passagerId\":\"" + pId + "\",\"nomPassager\":\"Luc\",\"montantFcfa\":5000}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/reservations/" + rId)).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/reservations/" + rId + "/confirmer").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dateDepart\":\"2026-12-24T08:00:00Z\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qrCode").value("qr-hmac"));
        mockMvc.perform(post("/api/v1/billets/" + bId + "/annuler")).andExpect(status().isOk());
        mockMvc.perform(post("/api/v1/billets/" + bId + "/reporter")).andExpect(status().isOk());
    }

    @Test
    void retourne_apiError_si_erreur_metier_ou_validation() throws Exception {
        when(service.trouverReservation(any())).thenThrow(new BusinessException(404, "RESERVATION_INTROUVABLE", "Introuvable"));
        mockMvc.perform(get("/api/v1/reservations/" + UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESERVATION_INTROUVABLE"));
        mockMvc.perform(post("/api/v1/reservations").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_INVALIDE"));
    }
}
