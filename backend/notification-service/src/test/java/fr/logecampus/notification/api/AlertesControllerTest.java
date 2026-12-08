package fr.logecampus.notification.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import fr.logecampus.commun.erreur.GestionnaireErreurs;
import fr.logecampus.commun.securite.SecuriteServiceConfig;
import fr.logecampus.notification.application.ServiceAlertes;
import fr.logecampus.notification.domaine.Alerte;

/** EF-24 : alertes réservées aux étudiants, critères validés, chacun ne gère que les siennes. */
@WebMvcTest(AlertesController.class)
@Import({SecuriteServiceConfig.class, GestionnaireErreurs.class})
class AlertesControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ServiceAlertes service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private static RequestPostProcessor etudiant(String id) {
        return jwt().jwt(j -> j.subject(id)).authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT"));
    }

    @Test
    void creer_lister_supprimer() throws Exception {
        Alerte alerte = Alerte.creer("a-1", "e-1", "SOA", "STUDIO", 35000L, Instant.parse("2026-12-07T10:00:00Z"));
        when(service.creer(eq("e-1"), eq("SOA"), eq("STUDIO"), eq(35000L))).thenReturn(alerte);
        when(service.lister("e-1")).thenReturn(List.of(alerte));
        when(service.supprimer("e-1", "a-1")).thenReturn(true);

        mvc.perform(post("/api/notifications/alertes").with(etudiant("e-1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"campus\":\"SOA\",\"type\":\"STUDIO\",\"loyerMaxFcfa\":35000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("a-1"))
                .andExpect(jsonPath("$.etudiantId").doesNotExist());
        mvc.perform(get("/api/notifications/alertes").with(etudiant("e-1")))
                .andExpect(jsonPath("$[0].loyerMaxFcfa").value(35000));
        mvc.perform(delete("/api/notifications/alertes/a-1").with(etudiant("e-1"))).andExpect(status().isNoContent());
        mvc.perform(delete("/api/notifications/alertes/a-1").with(etudiant("e-2"))).andExpect(status().isNotFound());
    }

    @Test
    void criteres_invalides_400_et_bailleur_403() throws Exception {
        mvc.perform(post("/api/notifications/alertes").with(etudiant("e-1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"campus\":\"PARIS\"}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/notifications/alertes").with(etudiant("e-1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"loyerMaxFcfa\":500}"))
                .andExpect(status().isBadRequest());
        when(service.creer(eq("e-1"), any(), any(), any())).thenThrow(new IllegalArgumentException(
                "Une alerte précise au moins un campus, un type ou un loyer maximal."));
        mvc.perform(post("/api/notifications/alertes").with(etudiant("e-1")).contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/notifications/alertes")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_BAILLEUR"))))
                .andExpect(status().isForbidden());
    }
}
