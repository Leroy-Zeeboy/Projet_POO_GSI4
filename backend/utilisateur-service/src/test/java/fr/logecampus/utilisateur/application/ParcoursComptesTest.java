package fr.logecampus.utilisateur.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.utilisateur.domaine.otp.CanalOtp;
import fr.logecampus.utilisateur.infrastructure.evenement.ConsommateurPaiements;

/** Parcours 4 (bailleur) et inscription étudiante de bout en bout dans le service (EF-02 à 06, EF-56, 58 à 60). */
class ParcoursComptesTest extends TestIntegration {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 1, 2, 3};
    private static final byte[] PDF = "%PDF-1.7 preuve".getBytes();

    @Autowired
    MockMvc mvc;

    @Autowired
    ConsommateurPaiements consommateur;

    @Test
    void un_nouvel_utilisateur_devient_bailleur_en_deposant_son_dossier() throws Exception {
        UUID nouveau = UUID.randomUUID();

        // EF-05 : l'inscription Keycloak donne ETUDIANT ; le dépôt du dossier bascule le compte en BAILLEUR.
        mvc.perform(formulaire(JPEG).with(utilisateur(nouveau, "ETUDIANT")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
        verify(roles).devenirBailleur(nouveau);
    }

    @Test
    void un_etudiant_inscrit_ne_devient_pas_bailleur() throws Exception {
        UUID inscrit = UUID.randomUUID();

        mvc.perform(formulaire(JPEG).with(utilisateur(inscrit, "ETUDIANT", "ETUDIANT_INSCRIT")))
                .andExpect(status().isForbidden());
        verify(roles, org.mockito.Mockito.never()).devenirBailleur(any());
    }

    @Test
    void un_dossier_a_corriger_avertit_le_bailleur_avec_le_motif() throws Exception {
        UUID bailleur = UUID.randomUUID();
        mvc.perform(formulaire(JPEG).with(utilisateur(bailleur, "BAILLEUR"))).andExpect(status().isCreated());

        mvc.perform(post("/api/comptes/bailleurs/{id}/decision", bailleur)
                        .with(utilisateur(UUID.randomUUID(), "ADMIN")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"DEMANDER_CORRECTION\",\"motif\":\"Pièce illisible\"}"))
                .andExpect(status().isOk());

        // EF-62 : « compte bailleur à corriger » est un événement clé notifié.
        verify(evenements).publier(eq(Topics.BAILLEUR_A_CORRIGER), eq(bailleur.toString()),
                org.mockito.ArgumentMatchers.argThat(p -> p instanceof Evenements.BailleurACorriger e
                        && bailleur.equals(e.bailleurId()) && "Pièce illisible".equals(e.motif())));
        verify(evenements, org.mockito.Mockito.never()).publier(eq(Topics.BAILLEUR_VALIDE), anyString(), any());
    }

    @Test
    void un_bailleur_s_inscrit_est_valide_et_son_telephone_ne_sort_jamais() throws Exception {
        UUID bailleur = UUID.randomUUID();
        UUID admin = UUID.randomUUID();

        String reponse = mvc.perform(formulaire(JPEG).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.numeroRetraitMasque").value("67•••••56"))
                .andReturn().getResponse().getContentAsString();
        assertThat(reponse).doesNotContain("677123456").doesNotContain("telephone");
        verify(stockage, times(2)).deposer(anyString(), any(), anyString());

        mvc.perform(formulaire(JPEG).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isConflict());

        mvc.perform(get("/interne/bailleurs/{id}/validation", bailleur).with(utilisateur(admin, "BAILLEUR")))
                .andExpect(jsonPath("$.peutPublier").value(false));

        String dossier = mvc.perform(get("/api/comptes/bailleurs/{id}", bailleur).with(utilisateur(admin, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pieces.length()").value(2))
                .andReturn().getResponse().getContentAsString();
        assertThat(dossier).doesNotContain("677123456");

        mvc.perform(post("/api/comptes/bailleurs/{id}/decision", bailleur).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"VALIDER\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDE"));
        verify(evenements).publier(eq(Topics.BAILLEUR_VALIDE), eq(bailleur.toString()), any());

        mvc.perform(get("/interne/bailleurs/{id}/validation", bailleur).with(utilisateur(admin, "BAILLEUR")))
                .andExpect(jsonPath("$.peutPublier").value(true));

        // RG-10 : seul un service (rôle SERVICE) lit le numéro de retrait ; un utilisateur reçoit 403.
        mvc.perform(get("/interne/bailleurs/{id}/coordonnees-retrait", bailleur).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/interne/bailleurs/{id}/coordonnees-retrait", bailleur).with(utilisateur(admin, "SERVICE")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("VALIDE"))
                .andExpect(jsonPath("$.operateurRetrait").value("MTN"))
                .andExpect(jsonPath("$.numeroRetrait").value("677123456"));

        mvc.perform(post("/api/comptes/bailleurs/{id}/decision", bailleur).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"REFUSER\",\"motif\":\"x\"}"))
                .andExpect(status().isConflict());

        mvc.perform(post("/api/comptes/bailleurs/{id}/suspension", bailleur).with(utilisateur(admin, "ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"motif\":\"Annonce frauduleuse\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("SUSPENDU"));
        verify(evenements).publier(eq(Topics.BAILLEUR_SUSPENDU), eq(bailleur.toString()), any());

        mvc.perform(get("/api/comptes/audit").with(utilisateur(admin, "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenu[?(@.cibleId == '" + bailleur + "')].action")
                        .value(org.hamcrest.Matchers.containsInAnyOrder("BAILLEUR_VALIDE", "BAILLEUR_SUSPENDU")));
    }

    @Test
    void seul_l_administrateur_decide_et_un_fichier_qui_n_est_pas_une_image_est_refuse() throws Exception {
        UUID bailleur = UUID.randomUUID();

        mvc.perform(formulaire("<html>".getBytes()).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isUnsupportedMediaType());

        mvc.perform(post("/api/comptes/bailleurs/{id}/decision", bailleur).with(utilisateur(bailleur, "BAILLEUR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"VALIDER\"}"))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/comptes/bailleurs").with(utilisateur(bailleur, "ETUDIANT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void un_otp_faux_decompte_les_essais_le_bon_est_horodate_puis_inutilisable() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID bail = UUID.randomUUID();
        ArgumentCaptor<String> code = ArgumentCaptor.forClass(String.class);
        when(envoiOtp.envoyer(anyString(), anyString(), code.capture(), any(), any()))
                .thenReturn(Set.of(CanalOtp.SMS, CanalOtp.EMAIL));

        String otpId = com.jayway.jsonpath.JsonPath.read(mvc.perform(post("/api/comptes/otp")
                        .with(utilisateur(etudiant, "ETUDIANT_INSCRIT")).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"finalite\":\"SIGNATURE_BAIL\",\"referenceObjet\":\"" + bail + "\"}"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.canaux.length()").value(2))
                .andReturn().getResponse().getContentAsString(), "$.otpId");

        String faux = code.getValue().equals("000000") ? "111111" : "000000";
        mvc.perform(post("/interne/otp/{id}/consommation", otpId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content(consommation(faux, etudiant, bail)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.essaisRestants").value(1));

        mvc.perform(post("/interne/otp/{id}/consommation", otpId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content(consommation(code.getValue(), etudiant, bail)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verifieLe").exists());

        mvc.perform(post("/interne/otp/{id}/consommation", otpId).with(utilisateur(etudiant, "ETUDIANT_INSCRIT"))
                        .contentType(MediaType.APPLICATION_JSON).content(consommation(code.getValue(), etudiant, bail)))
                .andExpect(status().isGone());
    }

    @Test
    void l_inscription_ne_suit_que_paiement_confirme_et_un_evenement_rejoue_est_ignore() throws Exception {
        UUID etudiant = UUID.randomUUID();
        mvc.perform(get("/api/comptes/etudiants/moi").with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statutInscription").value("VISITEUR"));

        String evenement = """
                {"eventId":"%s","type":"paiement.confirme","version":1,"occurredAt":"2026-12-02T09:15:00Z",
                 "payload":{"paiementId":"%s","type":"INSCRIPTION","montantFcfa":500,"referenceOperateur":"MTN-1",
                 "etudiantId":"%s"}}""".formatted(UUID.randomUUID(), UUID.randomUUID(), etudiant);
        consommateur.paiementConfirme(evenement);
        consommateur.paiementConfirme(evenement);

        mvc.perform(get("/api/comptes/etudiants/moi").with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statutInscription").value("INSCRIT"))
                .andExpect(jsonPath("$.recuNumero").exists());
        verify(roles, times(1)).attribuerEtudiantInscrit(etudiant);
        verify(evenements, times(1)).publier(eq(Topics.ETUDIANT_INSCRIT), eq(etudiant.toString()), any());

        mvc.perform(get("/api/comptes/stats").with(utilisateur(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etudiantsParStatut.INSCRIT").isNumber());
    }

    private static MockMultipartHttpServletRequestBuilder formulaire(byte[] piece) {
        MockMultipartHttpServletRequestBuilder requete = multipart("/api/comptes/bailleurs");
        requete.file(new MockMultipartFile("pieceIdentite", "cni.jpg", "image/jpeg", piece))
                .file(new MockMultipartFile("preuvePropriete", "titre.pdf", "application/pdf", PDF))
                .param("nomComplet", "Jean Mballa")
                .param("telephoneRetrait", "677123456")
                .param("operateurRetrait", "MTN")
                .param("typePiece", "CNI")
                .param("numeroPiece", "CNI-001")
                .param("adresse", "Ngoa-Ekellé, Yaoundé");
        return requete;
    }

    private static String consommation(String code, UUID utilisateur, UUID bail) {
        return "{\"code\":\"%s\",\"utilisateurId\":\"%s\",\"finalite\":\"SIGNATURE_BAIL\",\"referenceObjet\":\"%s\"}"
                .formatted(code, utilisateur, bail);
    }
}
