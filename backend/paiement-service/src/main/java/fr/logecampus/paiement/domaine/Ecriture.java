package fr.logecampus.paiement.domaine;

import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Ligne du grand livre, jamais modifiée ni supprimée : une correction est une écriture inverse.
 *
 * @param referenceOperateur référence de la transaction chez l'opérateur (écritures de COLLECTE seulement)
 * @param reference          numéro de quittance ou identifiant de l'opération, pour l'affichage
 */
public record Ecriture(
        Compte compte,
        Sens sens,
        NatureEcriture nature,
        MontantFcfa montant,
        UUID bailleurId,
        UUID logementId,
        String referenceOperateur,
        String reference) {

    public Ecriture {
        Objects.requireNonNull(compte, "compte");
        Objects.requireNonNull(sens, "sens");
        Objects.requireNonNull(nature, "nature");
        Objects.requireNonNull(montant, "montant");
        if (compte == Compte.BAILLEUR && bailleurId == null) {
            throw new IllegalArgumentException("Une écriture de solde virtuel exige un bailleur");
        }
    }

    public static Ecriture collecte(Sens sens, NatureEcriture nature, MontantFcfa montant, UUID bailleurId,
            UUID logementId, String referenceOperateur, String reference) {
        return new Ecriture(Compte.COLLECTE, sens, nature, montant, bailleurId, logementId, referenceOperateur, reference);
    }

    public static Ecriture bailleur(Sens sens, NatureEcriture nature, MontantFcfa montant, UUID bailleurId,
            UUID logementId, String reference) {
        return new Ecriture(Compte.BAILLEUR, sens, nature, montant, bailleurId, logementId, null, reference);
    }

    /** Valeur signée, pour les sommes : crédit positif, débit négatif. */
    public long signe() {
        return sens == Sens.CREDIT ? montant.valeur() : -montant.valeur();
    }
}
