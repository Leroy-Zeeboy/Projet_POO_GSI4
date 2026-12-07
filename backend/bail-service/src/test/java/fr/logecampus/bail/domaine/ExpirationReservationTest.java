package fr.logecampus.bail.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.bail.domaine.reservation.EtatReservation;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.bail.domaine.reservation.Reservation;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.etat.TransitionInterditeException;

/** TDD — expiration des réservations (RG-06, AGENTS.md section 8) : 48 h sans bail signé, délai paramétrable. */
class ExpirationReservationTest {

    private static final Instant CREATION = Instant.parse("2026-12-04T08:00:00Z");
    private static final Instant CONFIRMATION = Instant.parse("2026-12-04T09:00:00Z");
    private static final Duration QUARANTE_HUIT_HEURES = Duration.ofHours(48);

    @Test
    void la_confirmation_fixe_l_echeance_a_48_h() {
        Reservation reservation = confirmee(QUARANTE_HUIT_HEURES);

        assertThat(reservation.etat()).isEqualTo(EtatReservation.CONFIRMEE);
        assertThat(reservation.confirmeLe()).isEqualTo(CONFIRMATION);
        assertThat(reservation.expireLe()).isEqualTo(Instant.parse("2026-12-06T09:00:00Z"));
    }

    @Test
    void une_reservation_n_expire_pas_avant_l_echeance() {
        Reservation reservation = confirmee(QUARANTE_HUIT_HEURES);
        Instant justeAvant = CONFIRMATION.plus(QUARANTE_HUIT_HEURES).minusSeconds(1);

        assertThat(reservation.estEchue(justeAvant)).isFalse();
        assertThat(reservation.expirerSiEchue(justeAvant)).isFalse();
        assertThat(reservation.etat()).isEqualTo(EtatReservation.CONFIRMEE);
    }

    @Test
    void une_reservation_expire_a_l_echeance_exacte() {
        Reservation reservation = confirmee(QUARANTE_HUIT_HEURES);
        Instant echeance = CONFIRMATION.plus(QUARANTE_HUIT_HEURES);

        assertThat(reservation.expirerSiEchue(echeance)).isTrue();
        assertThat(reservation.etat()).isEqualTo(EtatReservation.EXPIREE);
        assertThat(reservation.motifAnnulation()).isEqualTo(MotifAnnulation.EXPIREE);
    }

    @Test
    void une_reservation_deja_expiree_n_expire_pas_deux_fois() {
        Reservation reservation = confirmee(QUARANTE_HUIT_HEURES);
        Instant apres = CONFIRMATION.plus(Duration.ofDays(3));
        reservation.expirerSiEchue(apres);

        assertThat(reservation.expirerSiEchue(apres.plusSeconds(60))).isFalse();
    }

    @Test
    void le_delai_vient_de_la_configuration() {
        Reservation reservation = confirmee(Duration.ofHours(24));

        assertThat(reservation.estEchue(CONFIRMATION.plus(Duration.ofHours(24)))).isTrue();
    }

    @Test
    void sans_delai_configure_la_reservation_n_expire_jamais() {
        Reservation reservation = confirmee(null);

        assertThat(reservation.expireLe()).isNull();
        assertThat(reservation.expirerSiEchue(CONFIRMATION.plus(Duration.ofDays(365)))).isFalse();
    }

    @Test
    void une_reservation_convertie_en_bail_n_expire_pas() {
        Reservation reservation = confirmee(QUARANTE_HUIT_HEURES);
        reservation.convertirEnBail();

        assertThat(reservation.expirerSiEchue(CONFIRMATION.plus(Duration.ofDays(10)))).isFalse();
        assertThat(reservation.etat()).isEqualTo(EtatReservation.CONVERTIE_EN_BAIL);
    }

    @Test
    void une_reservation_en_attente_de_paiement_n_a_pas_d_echeance() {
        Reservation reservation = ouverte();

        assertThat(reservation.expireLe()).isNull();
        assertThat(reservation.expirerSiEchue(CREATION.plus(Duration.ofDays(10)))).isFalse();
        assertThat(reservation.etat()).isEqualTo(EtatReservation.EN_ATTENTE_PAIEMENT);
    }

    @Test
    void une_reservation_annulee_ne_peut_plus_etre_confirmee() {
        Reservation reservation = ouverte();
        reservation.annuler(MotifAnnulation.ANNULATION_ETUDIANT);

        assertThatThrownBy(() -> reservation.confirmer(UUID.randomUUID(), CONFIRMATION, QUARANTE_HUIT_HEURES))
                .isInstanceOf(TransitionInterditeException.class);
    }

    private static Reservation confirmee(Duration delai) {
        Reservation reservation = ouverte();
        reservation.confirmer(UUID.randomUUID(), CONFIRMATION, delai);
        return reservation;
    }

    private static Reservation ouverte() {
        return Reservation.ouvrir(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "Studio Ngoa-Ekellé", MontantFcfa.de(50_000), CREATION);
    }
}
