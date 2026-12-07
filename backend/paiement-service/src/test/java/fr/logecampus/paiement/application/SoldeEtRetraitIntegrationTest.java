package fr.logecampus.paiement.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.ComptesBailleurs.CompteRetrait;
import fr.logecampus.paiement.domaine.ConditionsLogements.Conditions;
import fr.logecampus.paiement.domaine.Operateur;

/** Caution, crédit du solde virtuel et retraits (EF-30, EF-40, EF-41, RG-09, RG-10). */
class SoldeEtRetraitIntegrationTest extends IntegrationPaiementTest {

    private final UUID bailleur = UUID.randomUUID();
    private final UUID logement = UUID.randomUUID();

    private UUID cautionConfirmee(UUID etudiant, long caution) throws Exception {
        when(conditions.lire(logement)).thenReturn(Optional.of(new Conditions(logement, bailleur,
                MontantFcfa.de(25_000), MontantFcfa.de(caution), "PUBLIEE")));
        UUID id = idDe(payer(etudiant, UUID.randomUUID(), "{\"type\":\"CAUTION\",\"operateur\":\"ORANGE\","
                + "\"numeroPayeur\":\"691234567\",\"logementId\":\"" + logement + "\"}")
                .andExpect(status().isAccepted()).andExpect(jsonPath("$.montantFcfa").value(caution)));
        rappeler("orange", "OR-" + UUID.randomUUID(), id, "COLLECTE", caution, "CONFIRME").andExpect(status().isOk());
        return id;
    }

    private ResultActions retirer(long montant) throws Exception {
        return mvc.perform(post("/api/retraits").with(utilisateur(bailleur, "BAILLEUR"))
                .header("Idempotency-Key", UUID.randomUUID().toString())
                .contentType(MediaType.APPLICATION_JSON).content("{\"montantFcfa\":" + montant + "}"));
    }

    private void bailleurValide(boolean valide) {
        when(comptes.compteRetrait(bailleur))
                .thenReturn(Optional.of(new CompteRetrait(bailleur, valide, Operateur.MTN, "677000011")));
    }

    @Test
    void une_caution_confirmee_credite_le_solde_du_bailleur_du_montant_exact() throws Exception {
        cautionConfirmee(UUID.randomUUID(), 50_000);
        bailleurValide(true);
        mvc.perform(get("/api/soldes/moi").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soldeFcfa").value(50_000))
                .andExpect(jsonPath("$.numeroRetraitMasque").value("67•••••11"))
                .andExpect(jsonPath("$.numeroRetrait").doesNotExist());
        mvc.perform(get("/api/soldes/moi/mouvements").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.elements[0].nature").value("CAUTION"))
                .andExpect(jsonPath("$.elements[0].sens").value("CREDIT"));
    }

    @Test
    void une_caution_sans_montant_configure_est_refusee() throws Exception {
        when(conditions.lire(logement)).thenReturn(Optional.of(new Conditions(logement, bailleur,
                MontantFcfa.de(25_000), null, "PUBLIEE")));
        payer(UUID.randomUUID(), UUID.randomUUID(), "{\"type\":\"CAUTION\",\"operateur\":\"MTN\","
                + "\"numeroPayeur\":\"677123456\",\"logementId\":\"" + logement + "\"}")
                .andExpect(status().isConflict());
    }

    @Test
    void retrait_superieur_au_solde_refuse_puis_retrait_valide_debite_et_echec_recredite() throws Exception {
        cautionConfirmee(UUID.randomUUID(), 40_000);
        bailleurValide(true);

        retirer(40_001).andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.type").value("https://logecampus.cm/erreurs/solde-insuffisant"));

        UUID retrait = idDe(retirer(30_000).andExpect(status().isAccepted())
                .andExpect(jsonPath("$.statut").value("EN_ATTENTE"))
                .andExpect(jsonPath("$.numeroRetraitMasque").value("67•••••11")));
        verify(operateur).decaisser(eq(Operateur.MTN), eq(retrait.toString()), any(), eq("677000011"));
        mvc.perform(get("/api/soldes/moi").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.soldeFcfa").value(10_000));

        retirer(10_001).andExpect(status().isUnprocessableEntity());

        rappeler("mtn", "MTN-" + UUID.randomUUID(), retrait, "DECAISSEMENT", 30_000, "ECHEC")
                .andExpect(status().isOk());
        mvc.perform(get("/api/soldes/moi").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.soldeFcfa").value(40_000));
        mvc.perform(get("/api/retraits/" + retrait).with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.statut").value("ECHEC"));
        assertThat(publications(Topics.RETRAIT_EFFECTUE)).isZero();
    }

    @Test
    void retrait_confirme_sort_du_compte_de_collecte() throws Exception {
        cautionConfirmee(UUID.randomUUID(), 20_000);
        bailleurValide(true);
        UUID retrait = idDe(retirer(20_000).andExpect(status().isAccepted()));
        String reference = "MTN-" + UUID.randomUUID();
        rappeler("mtn", reference, retrait, "DECAISSEMENT", 20_000, "CONFIRME").andExpect(status().isOk());
        rappeler("mtn", reference, retrait, "DECAISSEMENT", 20_000, "CONFIRME").andExpect(status().isOk());
        assertThat(publications(Topics.RETRAIT_EFFECTUE)).isEqualTo(1);
        mvc.perform(get("/api/soldes/moi").with(utilisateur(bailleur, "BAILLEUR")))
                .andExpect(jsonPath("$.soldeFcfa").value(0));
        mvc.perform(get("/api/soldes/collecte/audit").param("action", "RETRAIT_CONFIRME")
                .with(utilisateur(UUID.randomUUID(), "ADMIN"))).andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void un_bailleur_non_valide_ne_retire_rien() throws Exception {
        cautionConfirmee(UUID.randomUUID(), 20_000);
        bailleurValide(false);
        retirer(1_000).andExpect(status().isForbidden());
    }

    @Test
    void le_compte_de_collecte_est_reserve_a_l_administrateur() throws Exception {
        mvc.perform(get("/api/soldes/collecte").with(utilisateur(bailleur, "BAILLEUR"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/soldes/collecte").with(utilisateur(UUID.randomUUID(), "ADMIN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.liquiditesFcfa").isNumber());
    }
}
