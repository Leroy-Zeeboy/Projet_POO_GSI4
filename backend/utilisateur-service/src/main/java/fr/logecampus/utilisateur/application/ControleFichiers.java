package fr.logecampus.utilisateur.application;

import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;

import fr.logecampus.utilisateur.domaine.commun.FichierRefuseException;
import fr.logecampus.utilisateur.domaine.commun.TypeFichier;

/** Contrôle côté serveur du type réel et de la taille des pièces (AGENTS.md, section 10). */
@Component
public class ControleFichiers {

    private static final Set<TypeFichier> TYPES_PIECES = Set.of(TypeFichier.JPEG, TypeFichier.PNG, TypeFichier.WEBP,
            TypeFichier.PDF);

    private final long tailleMax;

    public ControleFichiers(@Value("${logecampus.pieces.taille-max:5MB}") DataSize tailleMax) {
        this.tailleMax = tailleMax.toBytes();
    }

    public TypeFichier controlerPiece(Fichier fichier) {
        if (fichier == null || fichier.contenu() == null || fichier.contenu().length == 0) {
            throw new IllegalArgumentException("La pièce est obligatoire.");
        }
        if (fichier.contenu().length > tailleMax) {
            throw FichierRefuseException.tropLourd(tailleMax);
        }
        return TypeFichier.detecter(fichier.contenu())
                .filter(TYPES_PIECES::contains)
                .orElseThrow(FichierRefuseException::typeRefuse);
    }
}
