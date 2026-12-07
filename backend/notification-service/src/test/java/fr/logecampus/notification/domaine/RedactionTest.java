package fr.logecampus.notification.domaine;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/** EF-47, EF-62 : un événement clé produit une notification pour le bon destinataire, sans coordonnée (RG-02). */
class RedactionTest {

    @Test
    void compte_bailleur_valide() {
        List<NotificationARediger> n = Redaction.rediger("bailleur.valide", Map.of("bailleurId", "b-1"));

        assertThat(n).singleElement().satisfies(x -> {
            assertThat(x.destinataireId()).isEqualTo("b-1");
            assertThat(x.type()).isEqualTo(TypeNotification.COMPTE);
            assertThat(x.titre()).isEqualTo("Compte validé");
        });
    }

    @Test
    void paiement_confirme_avec_montant_en_fcfa_entiers() {
        List<NotificationARediger> n = Redaction.rediger("paiement.confirme",
                Map.of("etudiantId", "e-1", "type", "CAUTION", "montantFcfa", 125000));

        assertThat(n).singleElement().extracting(NotificationARediger::message)
                .isEqualTo("Votre paiement de caution de 125 000 FCFA est confirmé.");
    }

    @Test
    void paiement_en_echec_n_annonce_aucun_debit() {
        assertThat(Redaction.rediger("paiement.echoue", Map.of("etudiantId", "e-1", "type", "INSCRIPTION")))
                .singleElement().extracting(NotificationARediger::message)
                .asString().contains("a échoué").contains("Aucun montant");
    }

    @Test
    void sans_destinataire_dans_le_payload_rien_n_est_redige() {
        assertThat(Redaction.rediger("dossier.decide", Map.of("dossierId", "d-1", "decision", "ACCEPTE"))).isEmpty();
    }

    @Test
    void dossier_accepte_ou_refuse() {
        assertThat(Redaction.rediger("dossier.decide", Map.of("etudiantId", "e-1", "decision", "ACCEPTE")))
                .singleElement().extracting(NotificationARediger::message).asString().contains("accepté");
        assertThat(Redaction.rediger("dossier.decide", Map.of("etudiantId", "e-1", "decision", "REFUSE")))
                .singleElement().extracting(NotificationARediger::message).asString().contains("pas été retenu");
    }

    @Test
    void bail_signe_avertit_les_deux_parties() {
        assertThat(Redaction.rediger("bail.signe", Map.of("etudiantId", "e-1", "bailleurId", "b-1")))
                .extracting(NotificationARediger::destinataireId).containsExactly("e-1", "b-1");
    }

    @Test
    void panne_signalee_avertit_le_bailleur() {
        assertThat(Redaction.rediger("panne.signalee",
                Map.of("incidentId", "i", "bailId", "x", "type", "PLOMBERIE", "bailleurId", "b-1", "etudiantId", "e-1")))
                .singleElement().satisfies(x -> {
                    assertThat(x.destinataireId()).isEqualTo("b-1");
                    assertThat(x.message()).contains("plomberie");
                });
    }

    @Test
    void changement_de_statut_avertit_le_locataire_et_la_reouverture_le_bailleur() {
        assertThat(Redaction.rediger("incident.statut-change",
                Map.of("incidentId", "i", "statut", "PLANIFIE", "etudiantId", "e-1", "bailleurId", "b-1")))
                .extracting(NotificationARediger::destinataireId).containsExactly("e-1");
        assertThat(Redaction.rediger("incident.statut-change",
                Map.of("incidentId", "i", "statut", "ROUVERT", "etudiantId", "e-1", "bailleurId", "b-1")))
                .extracting(NotificationARediger::destinataireId).containsExactly("e-1", "b-1");
    }

    @Test
    void attribution_cite_affiche_la_date_limite_a_douala() {
        assertThat(Redaction.rediger("candidature.attribuee", Map.of("etudiantId", "e-1", "chambre", "A-12",
                "dateLimiteAcceptation", "2026-12-10T22:00:00Z")))
                .singleElement().extracting(NotificationARediger::message).asString()
                .contains("A-12").contains("10 décembre 2026 à 23h00");
    }

    @Test
    void retrait_ne_cite_jamais_le_numero() {
        assertThat(Redaction.rediger("retrait.effectue",
                Map.of("retraitId", "r", "bailleurId", "b-1", "montantFcfa", 40000L)))
                .singleElement().extracting(NotificationARediger::message).asString()
                .contains("40 000 FCFA").doesNotContainPattern("\\d{8,}");
    }

    @Test
    void topic_inconnu_ne_produit_rien() {
        assertThat(Redaction.rediger("annonce.publiee", Map.of("bailleurId", "b-1"))).isEmpty();
    }

    @Test
    void format_fcfa() {
        assertThat(Redaction.formaterFcfa(500)).isEqualTo("500 FCFA");
        assertThat(Redaction.formaterFcfa(1_250_000)).isEqualTo("1 250 000 FCFA");
    }

    @Test
    void compte_bailleur_a_corriger_avec_le_motif() {
        assertThat(Redaction.rediger("bailleur.a-corriger", Map.of("bailleurId", "b-1", "motif", "Pièce illisible")))
                .singleElement().satisfies(x -> {
                    assertThat(x.destinataireId()).isEqualTo("b-1");
                    assertThat(x.type()).isEqualTo(TypeNotification.COMPTE);
                    assertThat(x.titre()).isEqualTo("Compte à corriger");
                    assertThat(x.message()).contains("Pièce illisible");
                });
    }

    @Test
    void reservation_annulee_avertit_l_etudiant() {
        assertThat(Redaction.rediger("reservation.annulee",
                Map.of("etudiantId", "e-1", "motif", "EXPIREE")))
                .singleElement().satisfies(x -> {
                    assertThat(x.type()).isEqualTo(TypeNotification.RESERVATION);
                    assertThat(x.message()).contains("expiré");
                });
    }

    @Test
    void caution_remboursee_avec_montant() {
        assertThat(Redaction.rediger("paiement.rembourse",
                Map.of("etudiantId", "e-1", "type", "CAUTION", "montantFcfa", 50000)))
                .singleElement().extracting(NotificationARediger::message).asString()
                .contains("50 000 FCFA").contains("remboursée");
    }

    @Test
    void relance_et_retard_de_loyer() {
        assertThat(Redaction.rediger("loyer.relance", Map.of("etudiantId", "e-1", "mois", "2027-01",
                "dateEcheance", "2027-01-05", "montantFcfa", 25000, "etape", "J_MOINS_3")))
                .singleElement().satisfies(x -> {
                    assertThat(x.type()).isEqualTo(TypeNotification.LOYER);
                    assertThat(x.message()).isEqualTo("Votre loyer de 2027-01 est à payer avant le 5 janvier 2027 : 25 000 FCFA.");
                });
        assertThat(Redaction.rediger("loyer.en-retard", Map.of("etudiantId", "e-1", "mois", "2027-01")))
                .singleElement().extracting(NotificationARediger::message).asString().contains("en retard");
    }

    @Test
    void caution_restituee_avertit_les_deux_parties_avec_le_montant_restitue() {
        assertThat(Redaction.rediger("caution.restituee", Map.of("etudiantId", "e-1", "bailleurId", "b-1",
                "montantRestitueFcfa", 40000)))
                .hasSize(2)
                .allSatisfy(x -> assertThat(x.message()).contains("40 000 FCFA"))
                .extracting(NotificationARediger::destinataireId).containsExactly("e-1", "b-1");
    }

    @Test
    void caution_de_cite_restituee() {
        assertThat(Redaction.rediger("cite.caution-restituee", Map.of("etudiantId", "e-1",
                "montantRestitueFcfa", 15000)))
                .singleElement().satisfies(x -> {
                    assertThat(x.type()).isEqualTo(TypeNotification.CITE);
                    assertThat(x.message()).contains("15 000 FCFA");
                });
    }
}
