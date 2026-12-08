package fr.logecampus.logement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.logement.infrastructure.evenement.ConsommateurEvenements;

/** Publication (RG-03), photos (EF-13, RG-15), fiche (EF-21), favoris (EF-20), occupation et modération. */
class ParcoursLogementsTest extends TestIntegration {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2};
    private static final String ANNONCE = """
            {"titre":"Studio Ngoa-Ekellé","type":"STUDIO","campus":"YAOUNDE_1","adresse":"Rue 1, Ngoa-Ekellé",
             "distanceMinutes":8,"loyerMensuelFcfa":25000,"cautionFcfa":50000,"equipements":["FORAGE","GARDIEN"],
             "latitude":3.86,"longitude":11.5}""";

    @Autowired
    MockMvc mvc;

    @Autowired
    ConsommateurEvenements consommateur;

    UUID bailleur;

    @BeforeEach
    void bailleurValide() {
        bailleur = UUID.randomUUID();
        when(stockage.url(anyString())).thenAnswer(i -> "http://minio/" + i.getArgument(0));
        when(verificationBailleur.peutPublier(bailleur)).thenReturn(true);
    }

    @Test
    void un_bailleur_non_valide_ne_publie_pas() throws Exception {
        mvc.perform(post("/api/logements").with(utilisateur(UUID.randomUUID(), "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content(ANNONCE))
                .andExpect(status().isForbidden());
    }

    @Test
    void publication_photos_fiche_et_favoris() throws Exception {
        String id = publier();

        mvc.perform(photo(id, JPEG)).andExpect(status().isCreated());
        verify(evenements).publier(eq(Topics.ANNONCE_PUBLIEE), eq(id), any());
        verify(redimensionnement).demander(any());
        mvc.perform(photo(id, "texte".getBytes())).andExpect(status().isUnsupportedMediaType());
        mvc.perform(photo(id, JPEG)).andExpect(status().isCreated());
        mvc.perform(photo(id, JPEG)).andExpect(status().isConflict());

        UUID etudiant = UUID.randomUUID();
        String fiche = mvc.perform(get("/api/logements/{id}", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loyerAnnuelFcfa").value(300000))
                .andExpect(jsonPath("$.cautionFcfa").value(50000))
                .andExpect(jsonPath("$.reservationEnLigne").value(true))
                .andExpect(jsonPath("$.photos.length()").value(2))
                .andExpect(jsonPath("$.latitude").value(3.86))
                .andReturn().getResponse().getContentAsString();
        assertThat(fiche).doesNotContainIgnoringCase("telephone");

        mvc.perform(get("/api/logements/{id}", id).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/logements/{id}", id).with(utilisateur(UUID.randomUUID(), "BAILLEUR")))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/favoris/{id}", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isNoContent());
        mvc.perform(put("/api/favoris/{id}", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/favoris").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.length()").value(1));
        mvc.perform(delete("/api/favoris/{id}", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/logements/miens").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$[0].statut").value("PUBLIEE"));

        mvc.perform(put("/api/logements/{id}", id).with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content(ANNONCE.replace("25000", "30000")))
                .andExpect(jsonPath("$.loyerMensuelFcfa").value(30000));
        verify(evenements, org.mockito.Mockito.times(2)).publier(eq(Topics.ANNONCE_MODIFIEE), eq(id), any());

        mvc.perform(get("/interne/logements/{id}/conditions", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.cautionFcfa").value(50000))
                .andExpect(jsonPath("$.bailleurId").value(bailleur.toString()));
    }

    @Test
    void duplication_d_une_annonce_sans_ses_photos() throws Exception {
        String id = publier();

        // EF-16 : la copie reprend les caractéristiques ; elle n'apparaît au catalogue qu'avec sa première photo.
        mvc.perform(post("/api/logements/{id}/duplication", id).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("Studio Ngoa-Ekellé (copie)"))
                .andExpect(jsonPath("$.loyerMensuelFcfa").value(25000))
                .andExpect(jsonPath("$.cautionFcfa").value(50000))
                .andExpect(jsonPath("$.photos.length()").value(0));
        mvc.perform(get("/api/logements/miens").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.length()").value(2));

        mvc.perform(post("/api/logements/{id}/duplication", id).with(utilisateur(UUID.randomUUID(), "BAILLEUR")))
                .andExpect(status().isForbidden());
        when(verificationBailleur.peutPublier(bailleur)).thenReturn(false);
        mvc.perform(post("/api/logements/{id}/duplication", id).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void mise_a_jour_des_loyers_en_lot_tout_ou_rien() throws Exception {
        String a = publier();
        String b = publier();
        mvc.perform(photo(a, JPEG)).andExpect(status().isCreated());

        // EF-16 : plusieurs loyers d'un coup ; loyer annuel recalculé (× 12).
        mvc.perform(post("/api/logements/loyers").with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"loyers":[{"logementId":"%s","loyerMensuelFcfa":27000},
                                           {"logementId":"%s","loyerMensuelFcfa":28000}]}""".formatted(a, b)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].loyerMensuelFcfa").value(27000))
                .andExpect(jsonPath("$[1].loyerAnnuelFcfa").value(336000));
        verify(evenements).publier(eq(Topics.ANNONCE_MODIFIEE), eq(a), any());

        // Une annonce d'un autre bailleur ou un loyer trop bas : rien n'est modifié.
        String autre = UUID.randomUUID().toString();
        mvc.perform(post("/api/logements/loyers").with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"loyers":[{"logementId":"%s","loyerMensuelFcfa":30000},
                                           {"logementId":"%s","loyerMensuelFcfa":30000}]}""".formatted(a, autre)))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/logements/loyers").with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("""
                                {"loyers":[{"logementId":"%s","loyerMensuelFcfa":500}]}""".formatted(a)))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/logements/{id}", a).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.loyerMensuelFcfa").value(27000));
    }

    @Test
    void l_annonce_suit_reservation_annulation_bail_et_fin_de_bail() throws Exception {
        String id = publier();
        String bail = UUID.randomUUID().toString();

        consommateur.chambreReservee(evenement("chambre.reservee", "\"logementId\":\"" + id + "\""));
        assertStatut(id, "RESERVEE");
        mvc.perform(post("/api/logements/{id}/archivage", id).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isConflict());

        consommateur.reservationAnnulee(evenement("reservation.annulee", "\"logementId\":\"" + id + "\""));
        assertStatut(id, "PUBLIEE");

        String signe = evenement("bail.signe", "\"bailId\":\"" + bail + "\",\"logementId\":\"" + id + "\"");
        consommateur.bailSigne(signe);
        consommateur.bailSigne(signe);
        assertStatut(id, "LOUEE");

        consommateur.bailTermine(evenement("bail.termine", "\"bailId\":\"" + bail + "\""));
        assertStatut(id, "PUBLIEE");
    }

    @Test
    void moderation_signalement_suspension_audit_et_statistiques() throws Exception {
        String id = publier();
        UUID etudiant = UUID.randomUUID();
        UUID admin = UUID.randomUUID();

        mvc.perform(post("/api/logements/{id}/signalements", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motif\":\"Pas de forage\"}"))
                .andExpect(status().isForbidden());
        when(verificationVisites.aVisite(etudiant, UUID.fromString(id))).thenReturn(true);
        mvc.perform(post("/api/logements/{id}/signalements", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motif\":\"Pas de forage\"}"))
                .andExpect(status().isCreated());
        mvc.perform(get("/api/logements/signalees").with(utilisateur(admin, "ADMIN")))
                .andExpect(jsonPath("$[?(@.logementId == '" + id + "')].nombreSignalements").value(1))
                .andExpect(jsonPath("$[?(@.logementId == '" + id + "')].motif").value("Pas de forage"));

        mvc.perform(post("/api/logements/{id}/suspension", id).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motif\":\"Annonce trompeuse\"}"))
                .andExpect(jsonPath("$.statut").value("SUSPENDUE"));
        mvc.perform(get("/api/logements/{id}", id).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/logements/signalements?statut=ANNONCE_SUSPENDUE").with(utilisateur(admin, "ADMIN")))
                .andExpect(jsonPath("$[?(@.logementId == '" + id + "')]").isNotEmpty());
        mvc.perform(get("/api/logements/audit").with(utilisateur(admin, "ADMIN")))
                .andExpect(jsonPath("$[?(@.cibleId == '" + id + "')].action").value("ANNONCE_SUSPENDUE"));
        mvc.perform(post("/api/logements/{id}/retablissement", id).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(jsonPath("$.statut").value("PUBLIEE"));

        consommateur.bailleurSuspendu(evenement("bailleur.suspendu",
                "\"bailleurId\":\"" + bailleur + "\",\"motif\":\"Fraude\""));
        assertStatut(id, "SUSPENDUE");

        mvc.perform(get("/api/logements/stats").with(utilisateur(admin, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loyerMoyenMensuelParCampus.YAOUNDE_1").isNumber());
        mvc.perform(get("/api/logements/stats").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isForbidden());
    }

    private String publier() throws Exception {
        return JsonPath.read(mvc.perform(post("/api/logements").with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content(ANNONCE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("PUBLIEE"))
                .andReturn().getResponse().getContentAsString(), "$.id");
    }

    private org.springframework.test.web.servlet.RequestBuilder photo(String id, byte[] contenu) {
        return multipart("/api/logements/{id}/photos", id)
                .file(new MockMultipartFile("fichier", "photo.jpg", "image/jpeg", contenu))
                .with(utilisateur(bailleur, "BAILLEUR"));
    }

    private void assertStatut(String id, String statut) throws Exception {
        mvc.perform(get("/api/logements/{id}", id).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.statut").value(statut));
    }

    private static String evenement(String type, String payload) {
        return "{\"eventId\":\"%s\",\"type\":\"%s\",\"version\":1,\"occurredAt\":\"2026-12-04T10:00:00Z\",\"payload\":{%s}}"
                .formatted(UUID.randomUUID(), type, payload);
    }
}
