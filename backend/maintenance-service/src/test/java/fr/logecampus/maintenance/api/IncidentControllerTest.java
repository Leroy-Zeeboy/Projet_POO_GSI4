package fr.logecampus.maintenance.api;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import fr.logecampus.commun.erreur.GestionnaireErreurs;
import fr.logecampus.commun.etat.TransitionInterditeException;
import fr.logecampus.commun.securite.SecuriteServiceConfig;
import fr.logecampus.maintenance.application.ServiceIncidents;
import fr.logecampus.maintenance.domaine.AucunBailActifException;
import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.TypeIncident;

@WebMvcTest(IncidentController.class)
@Import({SecuriteServiceConfig.class, GestionnaireErreurs.class, ErreursMaintenance.class})
class IncidentControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    ServiceIncidents service;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private static Incident incident() {
        return Incident.signaler("inc-1", new BailActif("bail-1", "logement-1", "bailleur-1"), "etudiant-1",
                TypeIncident.PLOMBERIE, "Fuite sous l'évier", null, Instant.parse("2026-12-06T08:00:00Z"));
    }

    @Test
    void sans_jeton_401() throws Exception {
        mvc.perform(get("/api/incidents/miens")).andExpect(status().isUnauthorized());
    }

    @Test
    void le_locataire_signale_un_incident() throws Exception {
        when(service.signaler(eq("etudiant-1"), eq(TypeIncident.PLOMBERIE), any(), isNull())).thenReturn(incident());

        mvc.perform(multipart("/api/incidents")
                        .param("type", "PLOMBERIE")
                        .param("description", "Fuite sous l'évier")
                        .with(jwt().jwt(j -> j.subject("etudiant-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT_INSCRIT"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("RECU"))
                .andExpect(jsonPath("$.avecPhoto").value(false))
                .andExpect(jsonPath("$.bailleurId").doesNotExist())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsStringIgnoringCase("telephone"))));
    }

    @Test
    void sans_bail_actif_403() throws Exception {
        when(service.signaler(any(), any(), any(), any()))
                .thenThrow(new AucunBailActifException("Seul un locataire à bail actif peut signaler un incident."));

        mvc.perform(multipart("/api/incidents")
                        .param("type", "AUTRE")
                        .param("description", "Porte cassée")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Aucun bail actif"));
    }

    @Test
    void un_bailleur_ne_signale_pas() throws Exception {
        mvc.perform(multipart("/api/incidents")
                        .param("type", "AUTRE")
                        .param("description", "Porte cassée")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_BAILLEUR"))))
                .andExpect(status().isForbidden());
        verify(service, never()).signaler(any(), any(), any(), any());
    }

    @Test
    void description_trop_courte_400() throws Exception {
        mvc.perform(multipart("/api/incidents")
                        .param("type", "AUTRE")
                        .param("description", "ab")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ETUDIANT"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void transition_hors_ordre_409() throws Exception {
        when(service.resoudre("inc-1", "bailleur-1", null))
                .thenThrow(new TransitionInterditeException("RECU", "marquer résolu"));

        mvc.perform(post("/api/incidents/inc-1/resolution")
                        .with(jwt().jwt(j -> j.subject("bailleur-1"))
                                .authorities(new SimpleGrantedAuthority("ROLE_BAILLEUR"))))
                .andExpect(status().isConflict());
    }

    @Test
    void planification_sans_reponse_400() throws Exception {
        mvc.perform(post("/api/incidents/inc-1/planification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reponse\":\"\"}")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_BAILLEUR"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.reponse").exists());
    }

    @Test
    void indicateurs_reserves_a_l_admin() throws Exception {
        mvc.perform(get("/api/incidents/indicateurs")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_BAILLEUR"))))
                .andExpect(status().isForbidden());
    }
}
