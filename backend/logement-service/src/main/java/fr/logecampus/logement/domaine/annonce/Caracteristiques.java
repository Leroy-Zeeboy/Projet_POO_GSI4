package fr.logecampus.logement.domaine.annonce;

import java.util.Objects;
import java.util.Set;

import fr.logecampus.commun.argent.MontantFcfa;

/** Données saisies par le bailleur (EF-09, EF-10). La caution est facultative (RG-05). */
public record Caracteristiques(
        String titre,
        TypeLogement type,
        Campus campus,
        String adresse,
        int distanceMinutes,
        int nombrePieces,
        MontantFcfa loyerMensuel,
        MontantFcfa caution,
        int placesTotal,
        boolean visiteDisponible,
        Set<Equipement> equipements,
        Position position) {

    public static final MontantFcfa LOYER_MINIMUM = MontantFcfa.de(1000);

    public Caracteristiques {
        Objects.requireNonNull(titre, "titre");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(campus, "campus");
        Objects.requireNonNull(adresse, "adresse");
        Objects.requireNonNull(loyerMensuel, "loyerMensuel");
        if (loyerMensuel.compareTo(LOYER_MINIMUM) < 0) {
            throw new IllegalArgumentException("Le loyer mensuel doit être d'au moins 1 000 FCFA.");
        }
        if (caution != null && caution.valeur() == 0) {
            throw new IllegalArgumentException("Une caution configurée doit être positive.");
        }
        if (distanceMinutes < 0 || nombrePieces < 1 || placesTotal < 1) {
            throw new IllegalArgumentException("Distance, nombre de pièces ou de places invalides.");
        }
        equipements = equipements == null ? Set.of() : Set.copyOf(equipements);
    }

    /** EF-16 : mise à jour en lot ; le loyer annuel reste dérivé (× 12). */
    public Caracteristiques avecLoyer(MontantFcfa nouveauLoyer) {
        return new Caracteristiques(titre, type, campus, adresse, distanceMinutes, nombrePieces, nouveauLoyer, caution,
                placesTotal, visiteDisponible, equipements, position);
    }

    /** EF-16 : duplication ; le titre est marqué pour que le bailleur l'adapte. */
    public Caracteristiques copie() {
        String titreCopie = titre.length() > 110 ? titre.substring(0, 110) : titre;
        return new Caracteristiques(titreCopie + " (copie)", type, campus, adresse, distanceMinutes, nombrePieces,
                loyerMensuel, caution, placesTotal, visiteDisponible, equipements, position);
    }
}
