package fr.logecampus.commun.confidentialite;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VerificationRg02Test {

    @Test
    void detecte_un_champ_telephone_dans_un_dto() {
        assertThat(VerificationRg02.champsInterdits("fr.logecampus.commun.confidentialite.exemple"))
                .containsExactly("DtoFautif.telephone");
    }
}
