package fr.logecampus.notification.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import fr.logecampus.commun.confidentialite.VerificationRg02;

/** RG-02 : aucun DTO de l'API n'expose le téléphone du bailleur. */
class ConfidentialiteRg02Test {

    @Test
    void aucun_dto_n_expose_le_telephone_du_bailleur() {
        assertThat(VerificationRg02.champsInterdits("fr.logecampus.notification.api")).isEmpty();
    }
}
