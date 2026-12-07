package fr.logecampus.utilisateur.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.etat.TransitionInterditeException;
import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.DecisionAdministrateur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.IdentiteBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.Operateur;
import fr.logecampus.utilisateur.domaine.bailleur.TypePiece;

/** Cycle de vie du compte bailleur (EF-06, EF-58, RG-03), patron State. */
class BailleurTest {

    private static final Instant T0 = Instant.parse("2026-12-02T08:00:00Z");
    private static final UUID ADMIN = UUID.randomUUID();

    @Test
    void un_nouveau_compte_est_en_attente_et_ne_peut_pas_publier() {
        Bailleur bailleur = nouveau();

        assertThat(bailleur.etat()).isEqualTo(EtatBailleur.EN_ATTENTE);
        assertThat(bailleur.peutPublier()).isFalse();
    }

    @Test
    void un_compte_valide_peut_publier() {
        Bailleur bailleur = nouveau();

        bailleur.decider(DecisionAdministrateur.VALIDER, null, ADMIN, T0);

        assertThat(bailleur.etat()).isEqualTo(EtatBailleur.VALIDE);
        assertThat(bailleur.peutPublier()).isTrue();
        assertThat(bailleur.decidePar()).isEqualTo(ADMIN);
    }

    @Test
    void apres_une_correction_demandee_le_bailleur_soumet_a_nouveau() {
        Bailleur bailleur = nouveau();
        bailleur.decider(DecisionAdministrateur.DEMANDER_CORRECTION, "Pièce illisible", ADMIN, T0);

        bailleur.soumettreANouveau(identite("Jean Corrigé"), T0.plusSeconds(60));

        assertThat(bailleur.etat()).isEqualTo(EtatBailleur.EN_ATTENTE);
        assertThat(bailleur.identite().nomComplet()).isEqualTo("Jean Corrigé");
        assertThat(bailleur.decideLe()).isNull();
    }

    @Test
    void un_motif_est_obligatoire_pour_refuser_ou_demander_une_correction() {
        Bailleur bailleur = nouveau();

        assertThatThrownBy(() -> bailleur.decider(DecisionAdministrateur.REFUSER, " ", ADMIN, T0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(bailleur.etat()).isEqualTo(EtatBailleur.EN_ATTENTE);
    }

    @Test
    void un_compte_deja_valide_ne_peut_pas_etre_redecide() {
        Bailleur bailleur = nouveau();
        bailleur.decider(DecisionAdministrateur.VALIDER, null, ADMIN, T0);

        assertThatThrownBy(() -> bailleur.decider(DecisionAdministrateur.REFUSER, "Trop tard", ADMIN, T0))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void un_compte_refuse_ne_peut_pas_soumettre_a_nouveau() {
        Bailleur bailleur = nouveau();
        bailleur.decider(DecisionAdministrateur.REFUSER, "Faux document", ADMIN, T0);

        assertThatThrownBy(() -> bailleur.soumettreANouveau(identite("Autre"), T0))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void un_bailleur_valide_suspendu_ne_peut_plus_publier() {
        Bailleur bailleur = nouveau();
        bailleur.decider(DecisionAdministrateur.VALIDER, null, ADMIN, T0);

        bailleur.suspendre("Annonces frauduleuses", ADMIN, T0);

        assertThat(bailleur.etat()).isEqualTo(EtatBailleur.SUSPENDU);
        assertThat(bailleur.peutPublier()).isFalse();
        assertThatThrownBy(() -> bailleur.suspendre("Encore", ADMIN, T0))
                .isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void le_numero_de_retrait_n_est_expose_que_masque() {
        Bailleur bailleur = nouveau();

        assertThat(bailleur.numeroRetraitMasque()).isEqualTo("67•••••56");
        assertThat(bailleur.identite().toString()).doesNotContain("677123456");
    }

    private static Bailleur nouveau() {
        return Bailleur.inscrire(UUID.randomUUID(), identite("Jean Mballa"), T0);
    }

    private static IdentiteBailleur identite(String nom) {
        return new IdentiteBailleur(nom, "677123456", Operateur.MTN, TypePiece.CNI, "CNI-001", "Ngoa-Ekellé");
    }
}
