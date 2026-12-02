package cm.voyagecam.reservation.domain;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.domain.service.SignateurQR;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

class BilletStateAndQrTest {

    @Test
    void transitions_etat_billet_respectent_le_pattern_state() {
        Instant depart = Instant.now().plus(5, ChronoUnit.HOURS);
        Billet b1 = new Billet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 4, "Jean", depart, StatutBillet.EMIS, "qr");
        b1.embarquer();
        assertThat(b1.getStatut()).isEqualTo(StatutBillet.EMBARQUE);
        assertThatThrownBy(() -> b1.annuler(Instant.now())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> b1.reporter(Instant.now())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(b1::embarquer).isInstanceOf(BusinessException.class);

        Billet b2 = new Billet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 5, "Paul", depart, StatutBillet.EMIS, "qr");
        b2.annuler(Instant.now());
        assertThat(b2.getStatut()).isEqualTo(StatutBillet.ANNULE);
        assertThatThrownBy(b2::embarquer).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> b2.annuler(Instant.now())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> b2.reporter(Instant.now())).isInstanceOf(BusinessException.class);

        Billet b3 = new Billet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 6, "Marie", depart, StatutBillet.EMIS, "qr");
        b3.reporter(Instant.now());
        assertThat(b3.getStatut()).isEqualTo(StatutBillet.REPORTE);
        assertThatThrownBy(b3::embarquer).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> b3.annuler(Instant.now())).isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> b3.reporter(Instant.now())).isInstanceOf(BusinessException.class);
    }

    @Test
    void refuse_annulation_ou_report_moins_de_2h_avant_depart_et_verifie_hmac() {
        Instant departProche = Instant.now().plus(45, ChronoUnit.MINUTES);
        Billet b = new Billet(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), 1, "Ali", departProche, StatutBillet.EMIS, "qr");
        assertThatThrownBy(() -> b.annuler(Instant.now())).extracting("code").isEqualTo("ANNULATION_TARDIVE");
        assertThatThrownBy(() -> b.reporter(Instant.now())).extracting("code").isEqualTo("REPORT_TARDIF");

        SignateurQR signateur = new SignateurQR();
        String qr = signateur.signer(b.getId(), b.getDepartId(), "mon-secret");
        assertThat(signateur.verifier(qr, "mon-secret")).isTrue();
        assertThat(signateur.verifier(qr + "tampered", "mon-secret")).isFalse();
        assertThat(signateur.verifier(null, "mon-secret")).isFalse();
        assertThat(signateur.verifier("invalide", "mon-secret")).isFalse();
    }
}
