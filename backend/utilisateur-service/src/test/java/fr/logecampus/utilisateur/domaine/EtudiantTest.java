package fr.logecampus.utilisateur.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.etat.TransitionInterditeException;
import fr.logecampus.utilisateur.domaine.etudiant.EtatInscription;
import fr.logecampus.utilisateur.domaine.etudiant.Etudiant;

/** Inscription étudiante (EF-02, EF-03 ; RG-01). */
class EtudiantTest {

    @Test
    void un_visiteur_devient_inscrit_avec_un_recu_numerote() {
        Etudiant etudiant = Etudiant.nouveau(UUID.randomUUID(), "Aïcha Ndongo");
        Instant maintenant = Instant.parse("2026-12-02T09:15:00Z");

        etudiant.confirmerInscription("INS-2026-0001", maintenant);

        assertThat(etudiant.etat()).isEqualTo(EtatInscription.INSCRIT);
        assertThat(etudiant.recuNumero()).isEqualTo("INS-2026-0001");
        assertThat(etudiant.inscritLe()).isEqualTo(maintenant);
    }

    @Test
    void sans_recu_l_inscription_n_est_pas_confirmee() {
        Etudiant etudiant = Etudiant.nouveau(UUID.randomUUID(), "Aïcha Ndongo");

        assertThatThrownBy(() -> etudiant.confirmerInscription(" ", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(etudiant.estInscrit()).isFalse();
    }

    @Test
    void un_paiement_echoue_ramene_au_statut_visiteur() {
        assertThat(EtatInscription.VISITEUR.paiementLance().paiementEchoue()).isEqualTo(EtatInscription.VISITEUR);
        assertThatThrownBy(EtatInscription.INSCRIT::paiementEchoue).isInstanceOf(TransitionInterditeException.class);
    }
}
