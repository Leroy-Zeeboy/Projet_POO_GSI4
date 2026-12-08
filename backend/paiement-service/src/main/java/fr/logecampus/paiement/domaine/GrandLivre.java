package fr.logecampus.paiement.domaine;

import java.util.List;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Règles d'écriture du grand livre (EF-40, EF-57, RG-09).
 * Un paiement confirmé alimente le compte de collecte et crédite le solde virtuel du bailleur du montant exact ;
 * un paiement en échec n'écrit rien.
 */
public final class GrandLivre {

    private GrandLivre() {
    }

    public static List<Ecriture> ecrituresDeConfirmation(TypePaiement type, MontantFcfa montant, UUID bailleurId,
            UUID logementId, String referenceOperateur, String quittanceNumero) {
        NatureEcriture nature = NatureEcriture.de(type);
        Ecriture encaissement = Ecriture.collecte(Sens.CREDIT, nature, montant, bailleurId, logementId,
                referenceOperateur, quittanceNumero);
        if (!type.creditBailleur()) {
            return List.of(encaissement);
        }
        if (bailleurId == null) {
            throw new IllegalArgumentException("Un paiement " + type + " doit désigner le bailleur du logement");
        }
        return List.of(encaissement,
                Ecriture.bailleur(Sens.CREDIT, nature, montant, bailleurId, logementId, quittanceNumero));
    }

    /** Un paiement en échec ne crédite rien et ne produit aucune écriture (RG-09). */
    public static List<Ecriture> ecrituresDEchec() {
        return List.of();
    }

    public static MontantFcfa soldeBailleur(List<Ecriture> ecritures) {
        return somme(ecritures, Compte.BAILLEUR);
    }

    public static MontantFcfa liquidites(List<Ecriture> ecritures) {
        return somme(ecritures, Compte.COLLECTE);
    }

    private static MontantFcfa somme(List<Ecriture> ecritures, Compte compte) {
        long total = ecritures.stream().filter(e -> e.compte() == compte).mapToLong(Ecriture::signe).sum();
        return MontantFcfa.de(total);
    }
}
