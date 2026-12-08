package cm.santeconnect.facturation.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FacturePaiementTest {

    @Test
    void unPaiementReduitLeResteAPayer() {
        Facture facture = new Facture();
        facture.ajouterLigne("Consultation", new BigDecimal("5000"));
        facture.ajouterLigne("Paracétamol", new BigDecimal("1500"));

        facture.payer(new BigDecimal("2000"));

        assertEquals(new BigDecimal("4500"), facture.resteAPayer());
    }

    @Test
    void refuseUnPaiementNulOuNegatif() {
        Facture facture = new Facture();
        facture.ajouterLigne("Consultation", new BigDecimal("5000"));

        assertThrows(IllegalArgumentException.class, () -> facture.payer(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> facture.payer(new BigDecimal("-100")));
    }

    @Test
    void refuseUnPaiementSuperieurAuResteAPayer() {
        Facture facture = new Facture();
        facture.ajouterLigne("Consultation", new BigDecimal("5000"));
        facture.payer(new BigDecimal("3000"));

        assertThrows(IllegalArgumentException.class, () -> facture.payer(new BigDecimal("2500")));
    }
}
