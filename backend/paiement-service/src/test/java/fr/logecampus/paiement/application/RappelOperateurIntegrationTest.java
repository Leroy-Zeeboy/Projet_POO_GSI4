package fr.logecampus.paiement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.OperateurIndisponibleException;

/** Inscription de 500 FCFA et rappel signé, idempotent (EF-02, EF-03, RG-01, RG-09). */
class RappelOperateurIntegrationTest extends IntegrationPaiementTest {

    private static final String INSCRIPTION =
            "{\"type\":\"INSCRIPTION\",\"operateur\":\"MTN\",\"numeroPayeur\":\"677123456\",\"nomComplet\":\"Aïcha Ndongo\"}";

    @Test
    void inscription_confirmee_une_seule_fois_sur_rappel_signe() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), INSCRIPTION)
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.montantFcfa").value(500))
                .andExpect(jsonPath("$.numeroPayeurMasque").value("67•••••56")));
        verify(operateur).collecter(eq(Operateur.MTN), eq(id.toString()), any(), eq("677123456"));

        String reference = "MTN-" + UUID.randomUUID();
        rappeler("mtn", reference, id, "COLLECTE", 500, "CONFIRME").andExpect(status().isOk());
        rappeler("mtn", reference, id, "COLLECTE", 500, "CONFIRME").andExpect(status().isOk());

        mvc.perform(get("/api/paiements/" + id).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statut").value("CONFIRME"))
                .andExpect(jsonPath("$.quittanceNumero").isNotEmpty());
        assertThat(jdbc.sql("SELECT count(*) FROM quittance WHERE paiement_id = :p").param("p", id)
                .query(Long.class).single()).isEqualTo(1);
        assertThat(jdbc.sql("SELECT count(*) FROM ecriture_grand_livre WHERE operation_id = :p").param("p", id)
                .query(Long.class).single()).isEqualTo(1);
        assertThat(publications(Topics.PAIEMENT_CONFIRME)).isEqualTo(1);

        payer(etudiant, UUID.randomUUID(), INSCRIPTION).andExpect(status().isConflict())
                .andExpect(jsonPath("$.paiementId").value(id.toString()));
    }

    @Test
    void une_signature_invalide_ne_change_rien() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), INSCRIPTION));
        String corps = "{\"referenceOperateur\":\"MTN-x\",\"referenceClient\":\"" + id
                + "\",\"nature\":\"COLLECTE\",\"montantFcfa\":500,\"statut\":\"CONFIRME\"}";
        mvc.perform(post("/api/paiements/callback/mtn").header("X-Momo-Signature", "faux")
                .contentType(MediaType.APPLICATION_JSON).content(corps)).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/paiements/callback/mtn").contentType(MediaType.APPLICATION_JSON).content(corps))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/paiements/" + id).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
    }

    @Test
    void un_paiement_en_echec_ne_cree_ni_recu_ni_ecriture() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), INSCRIPTION));
        rappeler("mtn", "MTN-" + UUID.randomUUID(), id, "COLLECTE", 500, "ECHEC").andExpect(status().isOk());

        mvc.perform(get("/api/paiements/" + id).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statut").value("ECHEC"))
                .andExpect(jsonPath("$.quittanceNumero").doesNotExist());
        assertThat(jdbc.sql("SELECT count(*) FROM quittance WHERE paiement_id = :p").param("p", id)
                .query(Long.class).single()).isZero();
        assertThat(jdbc.sql("SELECT count(*) FROM ecriture_grand_livre WHERE operation_id = :p").param("p", id)
                .query(Long.class).single()).isZero();
        assertThat(publications(Topics.PAIEMENT_ECHOUE)).isEqualTo(1);
        assertThat(publications(Topics.PAIEMENT_CONFIRME)).isZero();
        // Réessayer après un échec = nouveau paiement.
        payer(etudiant, UUID.randomUUID(), INSCRIPTION).andExpect(status().isAccepted());
    }

    @Test
    void un_montant_incoherent_ne_confirme_rien() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), INSCRIPTION));
        rappeler("mtn", "MTN-" + UUID.randomUUID(), id, "COLLECTE", 100, "CONFIRME").andExpect(status().isConflict());
        mvc.perform(get("/api/paiements/" + id).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"));
    }

    @Test
    void la_meme_cle_d_idempotence_renvoie_le_paiement_d_origine() throws Exception {
        UUID etudiant = UUID.randomUUID();
        UUID cle = UUID.randomUUID();
        UUID id = idDe(payer(etudiant, cle, INSCRIPTION).andExpect(status().isAccepted()));
        payer(etudiant, cle, INSCRIPTION).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void operateur_indisponible_aucun_paiement_cree() throws Exception {
        UUID etudiant = UUID.randomUUID();
        doThrow(new OperateurIndisponibleException("refus", null)).when(operateur)
                .collecter(any(), anyString(), any(), anyString());
        payer(etudiant, UUID.randomUUID(), INSCRIPTION).andExpect(status().isBadGateway());
        assertThat(jdbc.sql("SELECT count(*) FROM paiement WHERE etudiant_id = :e").param("e", etudiant)
                .query(Long.class).single()).isZero();
    }

    @Test
    void le_paiement_d_un_autre_etudiant_est_interdit() throws Exception {
        UUID id = idDe(payer(UUID.randomUUID(), UUID.randomUUID(), INSCRIPTION));
        mvc.perform(get("/api/paiements/" + id).with(utilisateur(UUID.randomUUID(), "ETUDIANT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void le_grand_livre_refuse_modification_et_suppression() {
        assertThatThrownBy(() -> jdbc.sql("UPDATE ecriture_grand_livre SET montant_fcfa = 0").update())
                .hasMessageContaining("insertion seule");
        assertThatThrownBy(() -> jdbc.sql("DELETE FROM ecriture_grand_livre").update())
                .hasMessageContaining("insertion seule");
    }
}
