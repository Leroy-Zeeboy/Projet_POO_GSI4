package fr.logecampus.momo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ScenarioTest {

    @Test
    void la_fin_du_numero_choisit_le_scenario() {
        assertThat(Scenario.pour("677000001")).isEqualTo(Scenario.SUCCES);
        assertThat(Scenario.pour("677000099")).isEqualTo(Scenario.ECHEC);
        assertThat(Scenario.pour("677000098")).isEqualTo(Scenario.SANS_RAPPEL);
    }

    @Test
    void la_signature_est_stable() {
        assertThat(Signature.hmacSha256("s", "corps")).isEqualTo(Signature.hmacSha256("s", "corps")).hasSize(64);
    }
}
