package cm.santeconnect.facturation.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Facture {

    private record Ligne(String libelle, BigDecimal montant) {}

    private final List<Ligne> lignes = new ArrayList<>();
    private BigDecimal paye = BigDecimal.ZERO;

    public void ajouterLigne(String libelle, BigDecimal montant) {
        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant d'une ligne doit être strictement positif");
        }
        lignes.add(new Ligne(libelle, montant));
    }

    public BigDecimal total() {
        return lignes.stream()
                .map(Ligne::montant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void payer(BigDecimal montant) {
        if (montant.signum() <= 0) {
            throw new IllegalArgumentException("Le montant du paiement doit être strictement positif");
        }
        if (montant.compareTo(resteAPayer()) > 0) {
            throw new IllegalArgumentException("Le paiement dépasse le reste à payer");
        }
        paye = paye.add(montant);
    }

    public BigDecimal resteAPayer() {
        return total().subtract(paye);
    }
}
