package fr.logecampus.cite.application;

import org.springframework.stereotype.Component;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.cite.domaine.StockageFichiers;
import fr.logecampus.cite.domaine.TypeFichier;

/** Contrôle côté serveur du type réel et de la taille des fichiers (AGENTS.md, section 10 ; RG-15). */
@Component
class ControleFichiers {

    private final ParametresCite parametres;
    private final StockageFichiers stockage;

    ControleFichiers(ParametresCite parametres, StockageFichiers stockage) {
        this.parametres = parametres;
        this.stockage = stockage;
    }

    /** Pièce justificative : image ou PDF. */
    String deposerPiece(FichierRecu fichier) {
        TypeFichier type = controler(fichier);
        return stockage.deposer("cite/pieces", type.typeMime(), fichier.contenu());
    }

    /** Photo d'état des lieux : image uniquement. */
    String deposerPhoto(FichierRecu fichier) {
        TypeFichier type = controler(fichier);
        if (!type.estImage()) {
            throw new IllegalArgumentException("Seules les images sont acceptées pour les photos.");
        }
        return stockage.deposer("cite/etats-des-lieux", type.typeMime(), fichier.contenu());
    }

    private TypeFichier controler(FichierRecu fichier) {
        if (fichier.contenu().length == 0) {
            throw new IllegalArgumentException("Le fichier est vide.");
        }
        if (fichier.contenu().length > parametres.tailleMaxFichier().toBytes()) {
            throw new RegleCiteException("Le fichier dépasse " + parametres.tailleMaxFichier().toMegabytes() + " Mo.");
        }
        return TypeFichier.detecter(fichier.contenu())
                .orElseThrow(() -> new IllegalArgumentException("Type de fichier refusé : JPEG, PNG, WebP ou PDF uniquement."));
    }
}
