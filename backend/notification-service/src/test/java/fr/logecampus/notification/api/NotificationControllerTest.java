package fr.logecampus.notification.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.logecampus.commun.erreur.GestionnaireErreurs;
import fr.logecampus.commun.securite.SecuriteServiceConfig;
import fr.logecampus.notification.application.ServiceCentre;
import fr.logecampus.notification.domaine.Notification;
import fr.logecampus.notification.domaine.Preferences;
import fr.logecampus.notification.domaine.TypeNotification;

@WebMvcTest(NotificationController.class)
@Import({SecuriteServiceConfig.class, GestionnaireErreurs.class})
class NotificationControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ServiceCentre service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    void sans_jeton_401() throws Exception {
        mvc.perform(get("/api/notifications")).andExpect(status().isUnauthorized());
    }

    @Test
    void chacun_ne_lit_que_son_centre() throws Exception {
        when(service.lister("u-1")).thenReturn(List.of(new Notification("n-1", "u-1", TypeNotification.VISITE,
                "Visite confirmée", "Votre demande de visite est confirmée.",
                Instant.parse("2026-12-03T10:00:00Z"), false)));

        mvc.perform(get("/api/notifications").with(jwt().jwt(j -> j.subject("u-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("n-1"))
                .andExpect(jsonPath("$[0].lue").value(false))
                .andExpect(jsonPath("$[0].destinataireId").doesNotExist());
    }

    @Test
    void marquer_une_notification_d_un_autre_404() throws Exception {
        when(service.marquerLue("u-1", "n-autre")).thenReturn(false);

        mvc.perform(post("/api/notifications/n-autre/lecture").with(jwt().jwt(j -> j.subject("u-1"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void preferences_modifiees() throws Exception {
        when(service.modifierPreferences(eq("u-1"), any())).thenAnswer(i -> i.getArgument(1));

        mvc.perform(put("/api/notifications/preferences").with(jwt().jwt(j -> j.subject("u-1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferences\":[{\"type\":\"VISITE\",\"canaux\":[\"PUSH\"]}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferences.length()").value(TypeNotification.values().length));
    }

    @Test
    void preferences_invalides_400() throws Exception {
        mvc.perform(put("/api/notifications/preferences").with(jwt())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"preferences\":null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void appareil_enregistre() throws Exception {
        mvc.perform(post("/api/notifications/appareils").with(jwt().jwt(j -> j.subject("u-1")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"jeton\":\"ExponentPushToken[abc]\"}"))
                .andExpect(status().isNoContent());
        verify(service).enregistrerAppareil("u-1", "ExponentPushToken[abc]");
    }

    @Test
    void preferences_par_defaut() throws Exception {
        when(service.preferences("u-1")).thenReturn(Preferences.parDefaut());
        mvc.perform(get("/api/notifications/preferences").with(jwt().jwt(j -> j.subject("u-1"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferences[0].canaux.length()").value(3));
    }
}
