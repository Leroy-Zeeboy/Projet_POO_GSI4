package fr.logecampus.bail.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import fr.logecampus.bail.domaine.commun.OtpRefuseException;
import fr.logecampus.bail.domaine.port.CatalogueLogements.ConditionsLogement;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.bail.infrastructure.evenement.ConsommateurEvenements;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;

/** Parcours E06 → E10 / B05 → B07 : visite, dossier, réservation, bail signé, retard, états des lieux, fin. */
class ParcoursBailTest extends TestIntegration {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2};

    @Autowired
    MockMvc mvc;

    @Autowired
    ConsommateurEvenements consommateur;

    @Autowired
    ServiceReservations reservations;

    @Autowired
    JdbcClient jdbc;

    UUID logement;
    UUID bailleur;
    UUID etudiant;

    @BeforeEach
    void logementPublie() {
        logement = UUID.randomUUID();
        bailleur = UUID.randomUUID();
        etudiant = UUID.randomUUID();
        when(catalogue.conditions(logement)).thenReturn(new ConditionsLogement(logement, bailleur,
                MontantFcfa.de(25_000), MontantFcfa.de(50_000), "PUBLIEE", "Studio Ngoa-Ekellé", true));
        when(stockage.url(anyString())).thenAnswer(i -> "http://minio/" + i.getArgument(0));
    }

    @Test
    void parcours_complet_de_la_visite_a_la_fin_du_bail_resilie() throws Exception {
        LocalDate demain = LocalDate.now(ZoneId.of("Africa/Douala")).plusDays(1);

        // EF-25, EF-26 : visite gratuite, puis confirmée par le bailleur.
        String visite = json(post("/api/visites").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\",\"date\":\"%s\",\"creneau\":\"H09_11\"}".formatted(logement, demain), 201);
        assertThat(JsonPath.<String>read(visite, "$.titreLogement")).isEqualTo("Studio Ngoa-Ekellé");
        verify(evenements).publier(eq(Topics.VISITE_DEMANDEE), anyString(),
                argThat(p -> p instanceof Evenements.VisiteDemandee v && v.creneau().equals("9H_11H")
                        && etudiant.equals(v.etudiantId()) && bailleur.equals(v.bailleurId())));
        mvc.perform(post("/api/visites/{id}/decision", (String) JsonPath.read(visite, "$.id"))
                        .with(utilisateur(UUID.randomUUID(), "BAILLEUR")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"CONFIRMER\"}"))
                .andExpect(status().isForbidden());
        json(post("/api/visites/{id}/decision", (String) JsonPath.read(visite, "$.id"))
                .with(utilisateur(bailleur, "BAILLEUR")), "{\"decision\":\"CONFIRMER\"}", 200);
        // EF-62 : les destinataires voyagent dans l'événement pour que notification-service prévienne.
        verify(evenements).publier(eq(Topics.VISITE_DECIDEE), anyString(),
                argThat(p -> p instanceof Evenements.VisiteDecidee v && etudiant.equals(v.etudiantId())
                        && bailleur.equals(v.bailleurId()) && logement.equals(v.logementId())));
        mvc.perform(get("/interne/visites/effectuee").param("etudiantId", etudiant.toString())
                        .param("logementId", logement.toString()).with(utilisateur(bailleur, "SERVICE")))
                .andExpect(jsonPath("$.effectuee").value(false));

        // EF-28 : dossier ; le bailleur voit le contact de l'étudiant (pas l'inverse).
        String dossier = json(post("/api/dossiers").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\",\"contactEtudiant\":\"690112233\",\"dateEntreeSouhaitee\":\"%s\"}"
                        .formatted(logement, demain), 201);
        assertThat(dossier).doesNotContain("690112233");
        String dossierId = JsonPath.read(dossier, "$.id");
        verify(evenements).publier(eq(Topics.DOSSIER_DEPOSE), anyString(),
                argThat(p -> p instanceof Evenements.DossierDepose d && bailleur.equals(d.bailleurId())));
        mvc.perform(get("/api/dossiers/recus").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$[0].contactEtudiant").value("690112233"))
                .andExpect(jsonPath("$[0].nomEtudiant").value("Awa Ngono"))
                .andExpect(jsonPath("$[0].etape").value(2));

        // EF-30 : réservation en attente ; confirmée seulement sur paiement.confirme CAUTION.
        String reservation = json(post("/api/reservations").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\"}".formatted(logement), 201);
        assertThat(JsonPath.<String>read(reservation, "$.statut")).isEqualTo("EN_ATTENTE_PAIEMENT");
        assertThat(JsonPath.<Integer>read(reservation, "$.cautionFcfa")).isEqualTo(50_000);
        UUID paiement = UUID.randomUUID();
        String evenementCaution = evenement("paiement.confirme", """
                {"paiementId":"%s","type":"CAUTION","montantFcfa":50000,"etudiantId":"%s","logementId":"%s"}"""
                .formatted(paiement, etudiant, logement));
        consommateur.paiementConfirme(evenementCaution);
        consommateur.paiementConfirme(evenementCaution);
        verify(evenements).publier(eq(Topics.CHAMBRE_RESERVEE), anyString(), any());
        mvc.perform(get("/api/reservations/miennes").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$[0].statut").value("CONFIRMEE"))
                .andExpect(jsonPath("$[0].expireLe").isNotEmpty());

        // RG-07 : un autre étudiant ne peut plus réserver.
        mvc.perform(post("/api/reservations").with(utilisateur(UUID.randomUUID(), "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"logementId\":\"%s\"}".formatted(logement)))
                .andExpect(status().isConflict());

        // EF-29, EF-33 : dossier accepté, bail préparé (montants repris du logement).
        json(post("/api/dossiers/{id}/decision", dossierId).with(utilisateur(bailleur, "BAILLEUR")),
                "{\"decision\":\"ACCEPTER\"}", 200);
        verify(evenements).publier(eq(Topics.DOSSIER_DECIDE), anyString(),
                argThat(p -> p instanceof Evenements.DossierDecide d && etudiant.equals(d.etudiantId())
                        && bailleur.equals(d.bailleurId()) && logement.equals(d.logementId())));
        String bail = json(post("/api/baux").with(utilisateur(bailleur, "BAILLEUR")),
                "{\"dossierId\":\"%s\",\"dureeMois\":12,\"dateDebut\":\"%s\",\"penaliteRetardFcfa\":2000}"
                        .formatted(dossierId, demain), 201);
        String bailId = JsonPath.read(bail, "$.id");
        assertThat(JsonPath.<Integer>read(bail, "$.loyerAnnuelFcfa")).isEqualTo(300_000);
        mvc.perform(get("/api/baux/{id}/pdf", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isOk()).andExpect(content().contentType(MediaType.APPLICATION_PDF));
        mvc.perform(get("/api/baux/{id}", bailId).with(utilisateur(UUID.randomUUID(), "ETUDIANT_INSCRIT")))
                .andExpect(status().isForbidden());

        // EF-34 : signature OTP horodatée ; un code refusé donne 422.
        json(post("/api/baux/{id}/envoi-signature", bailId).with(utilisateur(bailleur, "BAILLEUR")), "", 200);
        UUID otpFaux = UUID.randomUUID();
        when(otp.consommer(eq(otpFaux), anyString(), any(), any())).thenThrow(new OtpRefuseException("Code faux"));
        mvc.perform(post("/api/baux/{id}/signature", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"otpId\":\"%s\",\"code\":\"000000\"}".formatted(otpFaux)))
                .andExpect(status().isUnprocessableEntity());
        Instant horodatage = Instant.parse("2026-12-05T09:00:00Z");
        when(otp.consommer(any(), eq("123456"), any(), any())).thenReturn(horodatage);
        String signe = signer(bailId, etudiant, "ETUDIANT_INSCRIT");
        assertThat(JsonPath.<String>read(signe, "$.statut")).isEqualTo("EN_ATTENTE_SIGNATURES");
        signe = signer(bailId, bailleur, "BAILLEUR");
        // RG-08 : caution déjà payée par la réservation, le bail devient actif.
        assertThat(JsonPath.<String>read(signe, "$.statut")).isEqualTo("ACTIF");
        verify(evenements).publier(eq(Topics.BAIL_SIGNE), eq(bailId),
                argThat(p -> p instanceof Evenements.BailSigne b && b.penaliteRetardFcfa() == 2000
                        && b.loyerMensuelFcfa() == 25_000));
        mvc.perform(get("/interne/baux/actif").param("etudiantId", etudiant.toString())
                        .with(utilisateur(bailleur, "SERVICE")))
                .andExpect(jsonPath("$.bailId").value(bailId));

        // EF-54 : état des lieux d'entrée, consultable par l'étudiant (E10).
        mvc.perform(multipart("/api/baux/{id}/etats-des-lieux", bailId)
                        .file(new MockMultipartFile("photos", "a.jpg", "image/jpeg", JPEG))
                        .param("nature", "ENTREE").param("realiseLe", "2026-12-06T10:00:00Z")
                        .with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isCreated());
        mvc.perform(multipart("/api/baux/{id}/etats-des-lieux", bailId)
                        .file(new MockMultipartFile("photos", "a.html", "text/html", "<html>".getBytes()))
                        .param("nature", "SORTIE").param("realiseLe", "2026-12-06T10:00:00Z")
                        .with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isUnsupportedMediaType());
        mvc.perform(get("/api/baux/{id}/etats-des-lieux", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nature").value("ENTREE"))
                .andExpect(jsonPath("$[0].photos[0]").value(org.hamcrest.Matchers.startsWith("http://minio/")));

        // EF-39 : loyer en retard puis payé.
        consommateur.loyerEnRetard(evenement("loyer.en-retard", "{\"bailId\":\"%s\"}".formatted(bailId)));
        mvc.perform(get("/api/baux/{id}", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.statut").value("EN_RETARD"));
        consommateur.loyerPaye(evenement("loyer.paye", "{\"bailId\":\"%s\"}".formatted(bailId)));
        mvc.perform(get("/api/baux/{id}", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.statut").value("ACTIF"));

        // EF-43 : résiliation anticipée (préavis 30 jours), puis sortie et fin → RESILIE.
        String resilie = json(post("/api/baux/{id}/resiliation", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{}", 200);
        LocalDate effet = LocalDate.parse(JsonPath.read(resilie, "$.dateEffetResiliation"));
        mvc.perform(post("/api/baux/{id}/fin", bailId).with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"dateSortie\":\"%s\"}".formatted(effet)))
                .andExpect(status().isConflict());
        mvc.perform(multipart("/api/baux/{id}/etats-des-lieux", bailId)
                        .param("nature", "SORTIE").param("realiseLe", "2027-01-06T10:00:00Z")
                        .param("degradationsFcfa", "15000").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/baux/{id}/fin", bailId).with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"dateSortie\":\"%s\"}".formatted(effet.minusDays(1))))
                .andExpect(status().isBadRequest());
        json(post("/api/baux/{id}/fin", bailId).with(utilisateur(bailleur, "BAILLEUR")),
                "{\"dateSortie\":\"%s\"}".formatted(effet), 200);
        verify(evenements).publier(eq(Topics.BAIL_TERMINE), eq(bailId),
                argThat(p -> p instanceof Evenements.BailTermine t && t.degradationsFcfa() == 15_000));
        mvc.perform(get("/api/baux/{id}", bailId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$.statut").value("RESILIE"));

        mvc.perform(get("/api/baux/stats").with(utilisateur(bailleur, "BAILLEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/baux/stats").with(utilisateur(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bauxParStatut.RESILIE").isNumber());
    }

    @Test
    void le_refus_du_dossier_annule_la_reservation_et_publie_reservation_annulee() throws Exception {
        String dossier = json(post("/api/dossiers").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\",\"contactEtudiant\":\"690112233\",\"dateEntreeSouhaitee\":\"2027-01-01\"}"
                        .formatted(logement), 201);
        json(post("/api/reservations").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\"}".formatted(logement), 201);
        UUID paiement = UUID.randomUUID();
        consommateur.paiementConfirme(evenement("paiement.confirme", """
                {"paiementId":"%s","type":"CAUTION","montantFcfa":50000,"etudiantId":"%s","logementId":"%s"}"""
                .formatted(paiement, etudiant, logement)));

        json(post("/api/dossiers/{id}/decision", (String) JsonPath.read(dossier, "$.id"))
                .with(utilisateur(bailleur, "BAILLEUR")), "{\"decision\":\"REFUSER\",\"motif\":\"Complet\"}", 200);

        verify(evenements).publier(eq(Topics.RESERVATION_ANNULEE), anyString(),
                argThat(p -> p instanceof Evenements.ReservationAnnulee r && r.motif() == MotifAnnulation.REFUS_BAILLEUR
                        && paiement.equals(r.paiementId())));
        mvc.perform(get("/api/reservations/miennes").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$[0].statut").value("ANNULEE"));
    }

    @Test
    void une_reservation_confirmee_expire_a_l_echeance_et_le_logement_se_libere() throws Exception {
        json(post("/api/reservations").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\"}".formatted(logement), 201);
        consommateur.paiementConfirme(evenement("paiement.confirme", """
                {"paiementId":"%s","type":"CAUTION","montantFcfa":50000,"etudiantId":"%s","logementId":"%s"}"""
                .formatted(UUID.randomUUID(), etudiant, logement)));
        jdbc.sql("UPDATE reservation SET expire_le = now() - interval '1 minute' WHERE logement_id = ?")
                .param(logement).update();

        assertThat(reservations.expirerEchues()).isGreaterThanOrEqualTo(1);

        verify(evenements).publier(eq(Topics.RESERVATION_ANNULEE), anyString(),
                argThat(p -> p instanceof Evenements.ReservationAnnulee r && r.motif() == MotifAnnulation.EXPIREE));
        json(post("/api/reservations").with(utilisateur(UUID.randomUUID(), "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\"}".formatted(logement), 201);
    }

    @Test
    void un_logement_sans_caution_ne_se_reserve_pas_en_ligne_et_un_echec_ne_reserve_rien() throws Exception {
        UUID sansCaution = UUID.randomUUID();
        when(catalogue.conditions(sansCaution)).thenReturn(new ConditionsLogement(sansCaution, bailleur,
                MontantFcfa.de(20_000), null, "PUBLIEE", "Chambre", true));
        mvc.perform(post("/api/reservations").with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"logementId\":\"%s\"}".formatted(sansCaution)))
                .andExpect(status().isConflict());

        json(post("/api/reservations").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")),
                "{\"logementId\":\"%s\"}".formatted(logement), 201);
        consommateur.paiementConfirme(evenement("paiement.confirme", """
                {"paiementId":"%s","type":"LOYER","montantFcfa":25000,"etudiantId":"%s","logementId":"%s"}"""
                .formatted(UUID.randomUUID(), etudiant, logement)));
        verify(evenements, never()).publier(eq(Topics.CHAMBRE_RESERVEE), anyString(), any());
        mvc.perform(get("/api/reservations/miennes").with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(jsonPath("$[0].statut").value("EN_ATTENTE_PAIEMENT"));
    }

    private String signer(String bailId, UUID qui, String role) throws Exception {
        return json(post("/api/baux/{id}/signature", bailId).with(utilisateur(qui, role)),
                "{\"otpId\":\"%s\",\"code\":\"123456\"}".formatted(UUID.randomUUID()), 200);
    }

    private String json(MockHttpServletRequestBuilder requete, String corps, int statut) throws Exception {
        if (!corps.isEmpty()) {
            requete.contentType(MediaType.APPLICATION_JSON).content(corps);
        }
        return mvc.perform(requete).andExpect(status().is(statut)).andReturn().getResponse()
                .getContentAsString();
    }

    private static String evenement(String type, String payload) {
        return """
                {"eventId":"%s","type":"%s","version":1,"occurredAt":"2026-12-05T08:00:00Z","payload":%s}"""
                .formatted(UUID.randomUUID(), type, payload);
    }
}
