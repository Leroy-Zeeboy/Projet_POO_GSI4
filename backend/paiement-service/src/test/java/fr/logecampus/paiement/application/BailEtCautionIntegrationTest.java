package fr.logecampus.paiement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.ConditionsLogements.Conditions;
import fr.logecampus.paiement.domaine.Operateur;

/** Échéancier sur bail.signe, loyer, remboursement (EF-31) et restitution de caution (EF-36, EF-42, RG-12). */
class BailEtCautionIntegrationTest extends IntegrationPaiementTest {

    @Autowired ServiceEvenementsRecus evenements;
    @Autowired ServiceEcheancier echeancier;

    private final UUID bailleur = UUID.randomUUID();
    private final UUID logement = UUID.randomUUID();
    private final UUID etudiant = UUID.randomUUID();

    private void recevoir(String type, String payload) throws Exception {
        evenements.recevoir(json.readTree("{\"eventId\":\"" + UUID.randomUUID() + "\",\"type\":\"" + type
                + "\",\"version\":1,\"occurredAt\":\"2026-12-07T08:00:00Z\",\"payload\":" + payload + "}"));
    }

    private UUID caution(long montant) throws Exception {
        when(conditions.lire(logement)).thenReturn(Optional.of(new Conditions(logement, bailleur,
                MontantFcfa.de(25_000), MontantFcfa.de(montant), "PUBLIEE")));
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), "{\"type\":\"CAUTION\",\"operateur\":\"MTN\","
                + "\"numeroPayeur\":\"677555444\",\"logementId\":\"" + logement + "\"}"));
        rappeler("mtn", "MTN-" + UUID.randomUUID(), id, "COLLECTE", montant, "CONFIRME").andExpect(status().isOk());
        return id;
    }

    private UUID bailSigne(LocalDate debut, int duree) throws Exception {
        UUID bail = UUID.randomUUID();
        String payload = "{\"bailId\":\"" + bail + "\",\"logementId\":\"" + logement + "\",\"etudiantId\":\"" + etudiant
                + "\",\"bailleurId\":\"" + bailleur + "\",\"loyerMensuelFcfa\":25000,\"cautionFcfa\":50000,"
                + "\"dateDebut\":\"" + debut + "\",\"dureeMois\":" + duree + ",\"penaliteRetardFcfa\":2000}";
        String enveloppe = "{\"eventId\":\"" + UUID.randomUUID() + "\",\"type\":\"bail.signe\",\"version\":1,"
                + "\"occurredAt\":\"2026-12-07T08:00:00Z\",\"payload\":" + payload + "}";
        evenements.recevoir(json.readTree(enveloppe));
        evenements.recevoir(json.readTree(enveloppe));
        return bail;
    }

    @Test
    void bail_signe_cree_l_echeancier_une_seule_fois_et_le_loyer_paye_le_mois() throws Exception {
        UUID bail = bailSigne(LocalDate.now().plusDays(10), 12);
        mvc.perform(get("/api/paiements/echeances").param("bailId", bail.toString())
                .with(utilisateur(etudiant, "ETUDIANT_INSCRIT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.echeances.length()").value(12))
                .andExpect(jsonPath("$.loyerAnnuelFcfa").value(300_000))
                .andExpect(jsonPath("$.prochaineEcheance.statut").value("A_PAYER"));

        UUID loyer = idDe(payer(etudiant, UUID.randomUUID(), "{\"type\":\"LOYER\",\"operateur\":\"MTN\","
                + "\"numeroPayeur\":\"677555444\",\"bailId\":\"" + bail + "\",\"periode\":\"MOIS\"}")
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.montantFcfa").value(25_000)));
        rappeler("mtn", "MTN-" + UUID.randomUUID(), loyer, "COLLECTE", 25_000, "CONFIRME").andExpect(status().isOk());

        mvc.perform(get("/api/paiements/echeances").param("bailId", bail.toString())
                .with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.echeances[0].statut").value("PAYE"))
                .andExpect(jsonPath("$.echeances[0].quittanceNumero").isNotEmpty());
        assertThat(publications(Topics.LOYER_PAYE)).isEqualTo(1);
        // EF-62 : destinataires de la notification « Loyer payé ».
        assertThat(payloadPublie(Topics.LOYER_PAYE))
                .containsEntry("etudiantId", etudiant.toString())
                .containsEntry("bailleurId", bailleur.toString());
        mvc.perform(get("/api/paiements/echeances").param("bailId", bail.toString())
                .with(utilisateur(UUID.randomUUID(), "ETUDIANT"))).andExpect(status().isForbidden());
    }

    @Test
    void reservation_refusee_par_le_bailleur_rembourse_la_caution() throws Exception {
        UUID paiement = caution(50_000);
        recevoir(Topics.RESERVATION_ANNULEE, "{\"reservationId\":\"" + UUID.randomUUID() + "\",\"logementId\":\""
                + logement + "\",\"etudiantId\":\"" + etudiant + "\",\"motif\":\"REFUS_BAILLEUR\"}");
        UUID remboursement = jdbc.sql("SELECT id FROM decaissement WHERE paiement_id = :p")
                .param("p", paiement).query(UUID.class).single();
        verify(operateur).decaisser(eq(Operateur.MTN), eq(remboursement.toString()), any(), eq("677555444"));

        rappeler("mtn", "MTN-" + UUID.randomUUID(), remboursement, "DECAISSEMENT", 50_000, "CONFIRME")
                .andExpect(status().isOk());
        mvc.perform(get("/api/paiements/" + paiement).with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(jsonPath("$.statut").value("REMBOURSE"));
        assertThat(publications(Topics.PAIEMENT_REMBOURSE)).isEqualTo(1);
    }

    @Test
    void annulation_par_l_etudiant_ne_rembourse_rien() throws Exception {
        UUID paiement = caution(50_000);
        recevoir(Topics.RESERVATION_ANNULEE, "{\"reservationId\":\"" + UUID.randomUUID() + "\",\"logementId\":\""
                + logement + "\",\"etudiantId\":\"" + etudiant + "\",\"motif\":\"ANNULATION_ETUDIANT\"}");
        assertThat(jdbc.sql("SELECT count(*) FROM decaissement WHERE paiement_id = :p").param("p", paiement)
                .query(Long.class).single()).isZero();
    }

    @Test
    void bail_termine_calcule_le_decompte_et_verse_la_part_restituee() throws Exception {
        caution(50_000);
        UUID bail = bailSigne(LocalDate.of(2026, 1, 10), 12);
        // Sortie avant la première échéance : aucun loyer impayé, caution rendue en entier.
        recevoir(Topics.BAIL_TERMINE, "{\"bailId\":\"" + bail + "\",\"degradationsFcfa\":0,\"dateSortie\":\"2026-01-05\"}");
        mvc.perform(get("/api/paiements/cautions/" + bail + "/decompte").with(utilisateur(etudiant, "ETUDIANT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cautionFcfa").value(50_000))
                .andExpect(jsonPath("$.loyersImpayesFcfa").value(0))
                .andExpect(jsonPath("$.montantRestitueFcfa").value(50_000))
                .andExpect(jsonPath("$.statut").value("CALCULE"));
        verify(operateur).decaisser(eq(Operateur.MTN), anyString(), eq(MontantFcfa.de(50_000)), eq("677555444"));
        assertThat(publications(Topics.CAUTION_RESTITUEE)).isEqualTo(1);
    }

    @Test
    void bail_termine_deduit_degradations_et_impayes() throws Exception {
        caution(50_000);
        UUID bail = bailSigne(LocalDate.of(2026, 1, 10), 12);
        recevoir(Topics.BAIL_TERMINE, "{\"bailId\":\"" + bail + "\",\"degradationsFcfa\":10000,\"dateSortie\":\"2026-01-20\"}");
        mvc.perform(get("/api/paiements/cautions/" + bail + "/decompte").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.loyersImpayesFcfa").value(25_000))
                .andExpect(jsonPath("$.degradationsFcfa").value(10_000))
                .andExpect(jsonPath("$.montantRestitueFcfa").value(15_000));
    }

    @Test
    void relance_j_moins_3_envoyee_une_seule_fois() throws Exception {
        UUID bail = bailSigne(LocalDate.now(java.time.ZoneId.of("Africa/Douala")).plusDays(3), 2);
        echeancier.relancer();
        echeancier.relancer();
        assertThat(jdbc.sql("SELECT count(*) FROM relance_envoyee WHERE bail_id = :b AND etape = 'J_MOINS_3'")
                .param("b", bail).query(Long.class).single()).isEqualTo(1);
        assertThat(publications(Topics.LOYER_EN_RETARD)).isZero();
    }
}
