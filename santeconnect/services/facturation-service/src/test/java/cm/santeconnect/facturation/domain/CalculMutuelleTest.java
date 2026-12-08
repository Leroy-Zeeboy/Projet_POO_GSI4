package cm.santeconnect.facturation.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class CalculMutuelleTest {

    @Test
    void calculeLaPartMutuelleEtLaPartPatient() {
        CalculMutuelle calcul = new CalculMutuelle();

        RepartitionMutuelle resultat = calcul.calculer(new BigDecimal("10000"), 80);

        assertEquals(new BigDecimal("8000.00"), resultat.partMutuelle());
        assertEquals(new BigDecimal("2000.00"), resultat.partPatient());
    }

    @Test
    void gereLesBornesDeTauxZeroEtCentPourCent() {
        CalculMutuelle calcul = new CalculMutuelle();

        RepartitionMutuelle sansMutuelle = calcul.calculer(new BigDecimal("5000"), 0);
        assertEquals(new BigDecimal("0.00"), sansMutuelle.partMutuelle());
        assertEquals(new BigDecimal("5000.00"), sansMutuelle.partPatient());

        RepartitionMutuelle priseEnChargeTotale = calcul.calculer(new BigDecimal("5000"), 100);
        assertEquals(new BigDecimal("5000.00"), priseEnChargeTotale.partMutuelle());
        assertEquals(new BigDecimal("0.00"), priseEnChargeTotale.partPatient());
    }

    @Test
    void refuseUnMontantNulOuNegatif() {
        CalculMutuelle calcul = new CalculMutuelle();

        assertThrows(IllegalArgumentException.class, () -> calcul.calculer(BigDecimal.ZERO, 80));
        assertThrows(IllegalArgumentException.class, () -> calcul.calculer(new BigDecimal("-1000"), 80));
    }

    @Test
    void refuseUnTauxHorsBornes() {
        CalculMutuelle calcul = new CalculMutuelle();

        assertThrows(IllegalArgumentException.class, () -> calcul.calculer(new BigDecimal("10000"), -5));
        assertThrows(IllegalArgumentException.class, () -> calcul.calculer(new BigDecimal("10000"), 120));
    }
}
