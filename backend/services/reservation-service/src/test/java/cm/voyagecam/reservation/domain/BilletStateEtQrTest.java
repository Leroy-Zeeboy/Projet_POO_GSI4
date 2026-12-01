package cm.voyagecam.reservation.domain;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.service.GenererQrImage;
import cm.voyagecam.reservation.domain.service.SigneurQrHmac;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class BilletStateEtQrTest {

    private Billet billetEmis(int montant, Instant dateDepart) {
        return new Billet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 12,
                "Jean Mballa", "+237690000000", montant, dateDepart, StatutBillet.EMIS, "qr-test");
    }

    @Test
    void pattern_state_gere_transitions_valides_et_refuse_transitions_interdites() {
        Instant depart = Instant.now().plus(48, ChronoUnit.HOURS);
        Billet emis = billetEmis(8000, depart);

        Billet embarque = emis.embarquer();
        assertThat(embarque.statut()).isEqualTo(StatutBillet.EMBARQUE);

        assertThatThrownBy(embarque::embarquer)
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("TRANSITION_BILLET_INVALIDE");
        assertThatThrownBy(() -> embarque.annuler(Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("TRANSITION_BILLET_INVALIDE");
        assertThatThrownBy(() -> embarque.reporter(Instant.now()))
                .isInstanceOf(BusinessException.class)
                .extracting("code").isEqualTo("TRANSITION_BILLET_INVALIDE");
    }

    @Test
    void applique_politique_annulation_et_report_selon_delai_depart() {
        Instant maintenant = Instant.now();
        Billet b30h = billetEmis(10000, maintenant.plus(30, ChronoUnit.HOURS));
        Billet.ResultatAnnulation res80 = b30h.annuler(maintenant);
        assertThat(res80.billetAnnule().statut()).isEqualTo(StatutBillet.ANNULE);
        assertThat(res80.montantRembourse()).isEqualTo(8000);

        assertThatThrownBy(() -> res80.billetAnnule().embarquer()).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> res80.billetAnnule().annuler(maintenant)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> res80.billetAnnule().reporter(maintenant)).isInstanceOf(BusinessException.class);

        Billet b6h = billetEmis(10000, maintenant.plus(6, ChronoUnit.HOURS));
        assertThat(b6h.annuler(maintenant).montantRembourse()).isEqualTo(5000);

        Billet reporte = b6h.reporter(maintenant);
        assertThat(reporte.statut()).isEqualTo(StatutBillet.REPORTE);
        assertThatThrownBy(() -> reporte.embarquer()).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> reporte.annuler(maintenant)).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> reporte.reporter(maintenant)).isInstanceOf(BusinessException.class);

        Billet b1h = billetEmis(10000, maintenant.plus(1, ChronoUnit.HOURS));
        assertThatThrownBy(() -> b1h.annuler(maintenant)).extracting("code").isEqualTo("ANNULATION_TARDIVE");
        assertThatThrownBy(() -> b1h.reporter(maintenant)).extracting("code").isEqualTo("REPORT_TARDIF");
    }

    @Test
    void signe_verifie_hmac_et_genere_image_png_qr() {
        SigneurQrHmac signeur = new SigneurQrHmac("cle-secrete-voyagecam-2026");
        UUID bId = UUID.randomUUID(), dId = UUID.randomUUID();

        String qr = signeur.genererContenuSigne(bId, dId, 7);
        assertThat(signeur.verifier(qr)).isTrue();
        assertThat(signeur.verifier(qr + "tampered")).isFalse();
        assertThat(signeur.verifier("invalide")).isFalse();

        byte[] png = GenererQrImage.enPng(qr, 200);
        assertThat(png.length).isGreaterThan(100);
        assertThat(png[0]).isEqualTo((byte) 0x89); // signature PNG
    }

    @Test
    void reservation_gere_confirmation_et_expiration() {
        Reservation r = new Reservation(UUID.randomUUID(), UUID.randomUUID(), 5,
                "Paul", "677000000", 5000, Instant.now().plus(10, ChronoUnit.HOURS),
                StatutReservation.EN_ATTENTE_PAIEMENT);

        Reservation conf = r.confirmer();
        assertThat(conf.statut()).isEqualTo(StatutReservation.CONFIRMEE);
        assertThat(conf.expirerSiEnAttente().statut()).isEqualTo(StatutReservation.CONFIRMEE);
        assertThat(r.expirerSiEnAttente().statut()).isEqualTo(StatutReservation.EXPIREE);
    }
}
