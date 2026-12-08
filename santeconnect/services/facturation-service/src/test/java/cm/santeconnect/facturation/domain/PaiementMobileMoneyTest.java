package cm.santeconnect.facturation.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PaiementMobileMoneyTest {

    @Test
    void paiementValideRetourneUnSuccesAvecReference() {
        PaiementMobileMoney simulateur = new PaiementMobileMoney();

        ResultatPaiement resultat = simulateur.payer(
                "677123456",
                OperateurMobileMoney.MTN_MOMO,
                new BigDecimal("5000")
        );

        assertEquals(StatutPaiement.SUCCES, resultat.statut());
        assertNotNull(resultat.reference());
    }

    @Test
    void refuseUnMontantNulOuNegatif() {
        PaiementMobileMoney simulateur = new PaiementMobileMoney();

        assertThrows(IllegalArgumentException.class, () ->
                simulateur.payer("677123456", OperateurMobileMoney.MTN_MOMO, BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () ->
                simulateur.payer("699123456", OperateurMobileMoney.ORANGE_MONEY, new BigDecimal("-500")));
    }

    @Test
    void refuseUnNumeroCamerounaisInvalide() {
        PaiementMobileMoney simulateur = new PaiementMobileMoney();

        assertThrows(IllegalArgumentException.class, () ->
                simulateur.payer("12345", OperateurMobileMoney.MTN_MOMO, new BigDecimal("5000")));
        assertThrows(IllegalArgumentException.class, () ->
                simulateur.payer("237677123456", OperateurMobileMoney.MTN_MOMO, new BigDecimal("5000")));
    }

    @Test
    void numeroTerminantPar00SimuleUnEchec() {
        PaiementMobileMoney simulateur = new PaiementMobileMoney();

        ResultatPaiement resultat = simulateur.payer(
                "677123400",
                OperateurMobileMoney.MTN_MOMO,
                new BigDecimal("5000")
        );

        assertEquals(StatutPaiement.ECHEC, resultat.statut());
        assertNull(resultat.reference());
    }
}
