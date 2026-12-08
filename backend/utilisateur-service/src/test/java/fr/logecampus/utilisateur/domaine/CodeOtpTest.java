package fr.logecampus.utilisateur.domaine;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import fr.logecampus.utilisateur.domaine.otp.CodeOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;
import fr.logecampus.utilisateur.domaine.otp.OtpExpireException;
import fr.logecampus.utilisateur.domaine.otp.OtpIncorrectException;

/** Code à usage unique (EF-04, EF-34) : durée de vie, essais limités, usage unique, objet vérifié. */
class CodeOtpTest {

    private static final Instant T0 = Instant.parse("2026-12-04T10:00:00Z");
    private static final UUID UTILISATEUR = UUID.randomUUID();
    private static final UUID BAIL = UUID.randomUUID();

    @Test
    void le_bon_code_est_horodate_puis_ne_sert_plus() {
        CodeOtp otp = emettre();

        assertThat(otp.verifier("123456", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0.plusSeconds(30)))
                .isEqualTo(T0.plusSeconds(30));
        assertThatThrownBy(() -> otp.verifier("123456", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0.plusSeconds(40)))
                .isInstanceOf(OtpExpireException.class);
    }

    @Test
    void le_code_n_est_pas_stocke_en_clair() {
        assertThat(emettre().codeHache()).doesNotContain("123456");
    }

    @Test
    void un_code_faux_decompte_un_essai_puis_les_essais_s_epuisent() {
        CodeOtp otp = emettre();

        assertThatThrownBy(() -> otp.verifier("000000", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0))
                .isInstanceOf(OtpIncorrectException.class)
                .satisfies(e -> assertThat(((OtpIncorrectException) e).essaisRestants()).isEqualTo(1));
        assertThatThrownBy(() -> otp.verifier("000001", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0))
                .isInstanceOf(OtpIncorrectException.class);
        assertThatThrownBy(() -> otp.verifier("123456", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0))
                .isInstanceOf(OtpExpireException.class);
    }

    @Test
    void un_code_expire_est_refuse() {
        CodeOtp otp = emettre();

        assertThatThrownBy(() -> otp.verifier("123456", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, T0.plusSeconds(300)))
                .isInstanceOf(OtpExpireException.class);
    }

    @Test
    void un_code_emis_pour_un_autre_bail_ou_un_autre_utilisateur_est_refuse() {
        CodeOtp otp = emettre();

        assertThatThrownBy(() -> otp.verifier("123456", UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, UUID.randomUUID(), T0))
                .isInstanceOf(OtpIncorrectException.class);
        assertThatThrownBy(() -> otp.verifier("123456", UUID.randomUUID(), FinaliteOtp.SIGNATURE_BAIL, BAIL, T0))
                .isInstanceOf(OtpIncorrectException.class);
    }

    @Test
    void la_signature_d_un_bail_exige_sa_reference() {
        assertThatThrownBy(() -> CodeOtp.emettre(UUID.randomUUID(), UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, null,
                "123456", 2, T0)).isInstanceOf(IllegalArgumentException.class);
    }

    private static CodeOtp emettre() {
        return CodeOtp.emettre(UUID.randomUUID(), UTILISATEUR, FinaliteOtp.SIGNATURE_BAIL, BAIL, "123456", 2,
                T0.plusSeconds(300));
    }
}
