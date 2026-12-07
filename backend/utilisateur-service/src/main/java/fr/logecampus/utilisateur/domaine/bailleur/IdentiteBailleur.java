package fr.logecampus.utilisateur.domaine.bailleur;

import java.util.Objects;

/**
 * Informations déclarées par le bailleur (EF-05). Le téléphone de retrait ne sort jamais du service (RG-02) :
 * il ne sert qu'à l'inscription et aux retraits (RG-10) ; on n'en expose que la forme masquée.
 */
public record IdentiteBailleur(
        String nomComplet,
        String telephoneRetrait,
        Operateur operateurRetrait,
        TypePiece typePiece,
        String numeroPiece,
        String adresse) {

    public IdentiteBailleur {
        Objects.requireNonNull(nomComplet, "nomComplet");
        Objects.requireNonNull(telephoneRetrait, "telephoneRetrait");
        Objects.requireNonNull(operateurRetrait, "operateurRetrait");
        Objects.requireNonNull(typePiece, "typePiece");
        Objects.requireNonNull(numeroPiece, "numeroPiece");
        Objects.requireNonNull(adresse, "adresse");
    }

    /** Le toString par défaut afficherait le téléphone dans les journaux (RG-02). */
    @Override
    public String toString() {
        return "IdentiteBailleur[" + nomComplet + "]";
    }
}
