package fr.logecampus.logement.application;

import java.util.List;
import java.util.UUID;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Caracteristiques;
import fr.logecampus.logement.domaine.annonce.Equipement;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;

/** Payloads publiés par logement-service (documentation/evenements.md). Aucune coordonnée du bailleur (RG-02). */
public final class Evenements {

    private Evenements() {
    }

    /** annonce.publiee et annonce.modifiee (v1). */
    public record Annonce1(UUID logementId, UUID bailleurId, String titre, String type, String campus,
            int distanceMinutes, long loyerMensuelFcfa, boolean verifie, int placesRestantes, boolean visiteDisponible,
            List<Equipement> equipements, Double latitude, Double longitude) {

        static Annonce1 de(Annonce annonce) {
            Caracteristiques c = annonce.caracteristiques();
            return new Annonce1(annonce.id(), annonce.bailleurId(), c.titre(), c.type().name(), c.campus().name(),
                    c.distanceMinutes(), c.loyerMensuel().valeur(), true, annonce.placesRestantes(),
                    c.visiteDisponible(), c.equipements().stream().sorted().toList(),
                    c.position() == null ? null : c.position().latitude(),
                    c.position() == null ? null : c.position().longitude());
        }
    }

    public record AnnonceStatutChange(UUID logementId, EtatAnnonce statut) {
    }
}
