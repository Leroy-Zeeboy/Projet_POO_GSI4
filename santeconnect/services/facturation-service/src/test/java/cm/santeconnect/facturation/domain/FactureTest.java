package cm.santeconnect.facturation.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FactureTest {

    @Test
    void totalEstLaSommeDesLignes() {
        Facture facture = new Facture();
        facture.ajouterLigne("Consultation", new BigDecimal("5000"));
        facture.ajouterLigne("Analyse sanguine", new BigDecimal("3000"));

        assertThat(facture.total()).isEqualByComparingTo("8000");
    }

    @Test
    void refuseUneLigneAuMontantNegatifOuNul() {
        Facture facture = new Facture();

        assertThatThrownBy(() -> facture.ajouterLigne("Erreur", new BigDecimal("-100")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> facture.ajouterLigne("Gratuit", BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
