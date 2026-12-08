package fr.logecampus.logement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

import fr.logecampus.logement.infrastructure.evenement.ConsommateurEvenements;

/** EF-08 : avis sur un logement et son bailleur ; RG-17 : réservés aux locataires ayant un bail avec ce bailleur. */
class ParcoursAvisTest extends TestIntegration {

    private static final String ANNONCE = """
            {"titre":"Studio Ngoa-Ekellé","type":"STUDIO","campus":"YAOUNDE_1","adresse":"Rue 1, Ngoa-Ekellé",
             "distanceMinutes":8,"loyerMensuelFcfa":25000}""";

    @Autowired
    MockMvc mvc;

    @Autowired
    ConsommateurEvenements consommateur;

    @Autowired
    JdbcClient jdbc;

    UUID bailleur;
    UUID locataire;
    String logement;
    String autreLogement;

    @BeforeEach
    void bailSigne() throws Exception {
        bailleur = UUID.randomUUID();
        locataire = UUID.randomUUID();
        when(stockage.url(anyString())).thenAnswer(i -> "http://minio/" + i.getArgument(0));
        when(verificationBailleur.peutPublier(bailleur)).thenReturn(true);
        logement = publier();
        autreLogement = publier();
        consommateur.bailSigne(evenement("bail.signe", """
                "bailId":"%s","logementId":"%s","etudiantId":"%s","bailleurId":"%s","loyerMensuelFcfa":25000,
                "cautionFcfa":50000,"dateDebut":"2026-12-10","dureeMois":12""".formatted(UUID.randomUUID(), logement,
                locataire, bailleur)));
    }

    @Test
    void un_locataire_note_le_logement_et_le_bailleur() throws Exception {
        deposer(locataire, logement, 4, "Logement propre, bailleur réactif.").andExpect(status().isCreated())
                .andExpect(jsonPath("$.note").value(4));
        // RG-17 : un bail avec ce bailleur suffit, même pour son autre logement.
        deposer(locataire, autreLogement, 2, "Bruyant le soir.").andExpect(status().isCreated());
        // Un seul avis par locataire et par logement.
        deposer(locataire, logement, 5, "Encore mieux.").andExpect(status().isConflict());

        String reponse = mvc.perform(get("/api/logements/{id}/avis", logement)
                        .with(utilisateur(UUID.randomUUID(), "ETUDIANT_INSCRIT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.noteMoyenneLogement").value(4.0))
                .andExpect(jsonPath("$.nombreAvisLogement").value(1))
                .andExpect(jsonPath("$.noteMoyenneBailleur").value(3.0))
                .andExpect(jsonPath("$.nombreAvisBailleur").value(2))
                .andExpect(jsonPath("$.avis[0].commentaire").value("Logement propre, bailleur réactif."))
                .andReturn().getResponse().getContentAsString();
        // L'auteur n'est jamais exposé.
        assertThat(reponse).doesNotContain(locataire.toString());
    }

    @Test
    void rg17_seul_un_locataire_du_bailleur_depose_un_avis() throws Exception {
        deposer(UUID.randomUUID(), logement, 5, "Très bien.").andExpect(status().isForbidden());
    }

    @Test
    void rg02_un_avis_ne_transmet_aucun_numero_de_telephone() throws Exception {
        deposer(locataire, logement, 5, "Appelez-moi au 6 77 12 34 56").andExpect(status().isBadRequest());
        deposer(locataire, logement, 0, "Note hors bornes.").andExpect(status().isBadRequest());
    }

    @Test
    void un_avis_signale_est_modere_par_l_administrateur() throws Exception {
        String avis = JsonPath.read(deposer(locataire, logement, 1, "Inacceptable.").andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString(), "$.id");

        mvc.perform(post("/api/logements/avis/{id}/signalement", avis).with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motif\":\"Propos injurieux\"}"))
                .andExpect(status().isNoContent());
        UUID admin = UUID.randomUUID();
        mvc.perform(get("/api/logements/avis/signales").with(utilisateur(admin, "ADMIN")))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].motifSignalement").value("Propos injurieux"))
                .andExpect(jsonPath("$[0].titreLogement").value("Studio Ngoa-Ekellé"));
        mvc.perform(get("/api/logements/avis/signales").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isForbidden());

        mvc.perform(post("/api/logements/avis/{id}/moderation", avis).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"MASQUER\",\"motif\":\"Injurieux\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("MASQUE"));
        mvc.perform(get("/api/logements/{id}/avis", logement).with(utilisateur(locataire, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.avis.length()").value(0))
                .andExpect(jsonPath("$.nombreAvisLogement").value(0));
        // EF-60 : décision tracée.
        assertThat(jdbc.sql("SELECT count(*) FROM journal_audit WHERE action = 'AVIS_MASQUE' AND cible_id = ?")
                .param(UUID.fromString(avis)).query(Long.class).single()).isEqualTo(1);
        // Un avis masqué ne se signale plus (patron State).
        mvc.perform(post("/api/logements/avis/{id}/moderation", avis).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"CONSERVER\"}"))
                .andExpect(status().isConflict());
    }

    private ResultActions deposer(UUID etudiant, String logementId, int note, String commentaire) throws Exception {
        return mvc.perform(post("/api/logements/{id}/avis", logementId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"note\":%d,\"commentaire\":\"%s\"}".formatted(note, commentaire)));
    }

    private String publier() throws Exception {
        return JsonPath.read(mvc.perform(post("/api/logements").with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content(ANNONCE))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.id");
    }

    private static String evenement(String type, String payload) {
        return "{\"eventId\":\"%s\",\"type\":\"%s\",\"version\":1,\"occurredAt\":\"2026-12-04T10:00:00Z\",\"payload\":{%s}}"
                .formatted(UUID.randomUUID(), type, payload);
    }
}
