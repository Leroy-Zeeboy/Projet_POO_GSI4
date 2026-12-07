package fr.logecampus.cite.domaine.etatdeslieux;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.etat.TransitionInterditeException;

/** EF-54 : checklist, photos, signature et caution restituée. */
class EtatDesLieuxTest {

    private static final Instant T0 = Instant.parse("2026-12-07T08:00:00Z");
    private static final UUID CANDIDATURE = UUID.randomUUID();
    private static final List<ElementChecklist> CHECKLIST = List.of(
            ElementChecklist.vierge("PORTE", "Porte et serrure"), ElementChecklist.vierge("LIT", "Lit et matelas"));

    @Test
    void on_ne_signe_pas_une_checklist_incomplete() {
        EtatDesLieux entree = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.ENTREE, CHECKLIST);
        entree.renseigner("PORTE", EtatElement.BON, null, null);

        assertThatThrownBy(() -> entree.signer(T0)).isInstanceOf(RegleCiteException.class);
        assertThat(entree.statut()).isEqualTo(StatutEtatDesLieux.A_FAIRE);
    }

    @Test
    void un_etat_des_lieux_signe_ne_se_modifie_plus() {
        EtatDesLieux entree = entreeSignee();

        assertThatThrownBy(() -> entree.renseigner("LIT", EtatElement.DEGRADE, null, null))
                .isInstanceOf(TransitionInterditeException.class);
        assertThatThrownBy(() -> entree.ajouterPhoto("p.jpg", 6)).isInstanceOf(TransitionInterditeException.class);
    }

    @Test
    void la_retenue_saisie_a_l_entree_est_ignoree() {
        EtatDesLieux entree = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.ENTREE, CHECKLIST);
        entree.renseigner("PORTE", EtatElement.DEGRADE, "Serrure dure", MontantFcfa.de(5_000));

        assertThat(entree.elements().get(0).retenue()).isEqualTo(MontantFcfa.ZERO);
    }

    @Test
    void les_photos_sont_limitees() {
        EtatDesLieux entree = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.ENTREE, CHECKLIST);
        entree.ajouterPhoto("1.jpg", 2);
        entree.ajouterPhoto("2.jpg", 2);

        assertThatThrownBy(() -> entree.ajouterPhoto("3.jpg", 2)).isInstanceOf(RegleCiteException.class);
    }

    @Test
    void la_sortie_signee_calcule_la_caution_restituee() {
        EtatDesLieux sortie = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.SORTIE, CHECKLIST);
        sortie.renseigner("PORTE", EtatElement.DEGRADE, "Serrure cassée", MontantFcfa.de(7_500));
        sortie.renseigner("LIT", EtatElement.USAGE_NORMAL, null, null);

        sortie.signerSortie(T0, entreeSignee(), MontantFcfa.de(25_000));

        assertThat(sortie.statut()).isEqualTo(StatutEtatDesLieux.SIGNE);
        assertThat(sortie.cautionRestituee()).isEqualTo(MontantFcfa.de(17_500));
    }

    @Test
    void la_sortie_exige_une_entree_signee() {
        EtatDesLieux entree = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.ENTREE, CHECKLIST);
        EtatDesLieux sortie = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.SORTIE, CHECKLIST);
        sortie.renseigner("PORTE", EtatElement.BON, null, null);
        sortie.renseigner("LIT", EtatElement.BON, null, null);

        assertThatThrownBy(() -> sortie.signerSortie(T0, entree, MontantFcfa.de(25_000)))
                .isInstanceOf(RegleCiteException.class);
    }

    private static EtatDesLieux entreeSignee() {
        EtatDesLieux entree = EtatDesLieux.nouveau(UUID.randomUUID(), CANDIDATURE, TypeEtatDesLieux.ENTREE, CHECKLIST);
        entree.renseigner("PORTE", EtatElement.BON, null, null);
        entree.renseigner("LIT", EtatElement.BON, null, null);
        entree.signer(T0);
        return entree;
    }
}
