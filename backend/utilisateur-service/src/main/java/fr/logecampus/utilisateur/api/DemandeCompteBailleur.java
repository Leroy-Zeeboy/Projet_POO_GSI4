package fr.logecampus.utilisateur.api;

import org.springframework.web.multipart.MultipartFile;

import fr.logecampus.utilisateur.domaine.bailleur.Operateur;
import fr.logecampus.utilisateur.domaine.bailleur.TypePiece;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Formulaire B01 (multipart). Seul message où le téléphone du bailleur circule : il n'est jamais renvoyé (RG-02).
 */
record DemandeCompteBailleur(
        @NotBlank @Size(min = 3, max = 150) String nomComplet,
        @NotBlank @Pattern(regexp = "^(237)?6\\d{8}$", message = "Numéro Mobile Money camerounais attendu (6XXXXXXXX)")
        String telephoneRetrait,
        @NotNull Operateur operateurRetrait,
        @NotNull TypePiece typePiece,
        @NotBlank @Size(max = 50) String numeroPiece,
        @NotBlank @Size(max = 255) String adresse,
        @NotNull MultipartFile pieceIdentite,
        @NotNull MultipartFile preuvePropriete) {

    @Override
    public String toString() {
        return "DemandeCompteBailleur[" + nomComplet + "]";
    }
}
