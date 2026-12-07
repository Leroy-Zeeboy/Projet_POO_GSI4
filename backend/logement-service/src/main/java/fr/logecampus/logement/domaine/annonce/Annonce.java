package fr.logecampus.logement.domaine.annonce;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.logement.domaine.commun.AccesRefuseException;

/** Annonce d'un logement, rattachée à son bailleur (EF-09 à EF-14). */
public class Annonce {

    private final UUID id;
    private final UUID bailleurId;
    private Caracteristiques caracteristiques;
    private int placesRestantes;
    private EtatAnnonce etat;
    private final Instant creeLe;
    private final long version;

    public Annonce(UUID id, UUID bailleurId, Caracteristiques caracteristiques, int placesRestantes, EtatAnnonce etat,
            Instant creeLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.caracteristiques = Objects.requireNonNull(caracteristiques);
        this.placesRestantes = placesRestantes;
        this.etat = Objects.requireNonNull(etat);
        this.creeLe = creeLe;
        this.version = version;
    }

    /** RG-03 : l'appelant a vérifié que le bailleur est validé ; il publie alors directement. */
    public static Annonce publier(UUID id, UUID bailleurId, Caracteristiques caracteristiques, Instant maintenant) {
        return new Annonce(id, bailleurId, caracteristiques, caracteristiques.placesTotal(), EtatAnnonce.PUBLIEE,
                maintenant, 0);
    }

    public void verifierProprietaire(UUID utilisateur) {
        if (!bailleurId.equals(utilisateur)) {
            throw new AccesRefuseException("Cette annonce appartient à un autre bailleur.");
        }
    }

    public void modifier(Caracteristiques nouvelles) {
        etat = etat.modifier();
        int occupees = caracteristiques.placesTotal() - placesRestantes;
        if (nouvelles.placesTotal() < occupees) {
            throw new IllegalArgumentException("Le nombre de places ne peut pas être inférieur aux places occupées.");
        }
        placesRestantes = nouvelles.placesTotal() - occupees;
        caracteristiques = nouvelles;
    }

    /** chambre.reservee (RG-07). */
    public void reserver() {
        etat = etat.reserver();
        placesRestantes = Math.max(0, placesRestantes - 1);
    }

    /** bail.signe : la place réservée devient louée, ou une place libre est prise. */
    public void louer() {
        boolean etaitReservee = etat == EtatAnnonce.RESERVEE;
        etat = etat.louer();
        if (!etaitReservee) {
            placesRestantes = Math.max(0, placesRestantes - 1);
        }
    }

    /** Réservation annulée ou expirée, ou fin de bail. */
    public void liberer() {
        etat = etat.liberer();
        placesRestantes = Math.min(caracteristiques.placesTotal(), placesRestantes + 1);
    }

    public void archiver() {
        etat = etat.archiver();
    }

    /** EF-58, RG-16 : retirée du catalogue. */
    public void suspendre() {
        etat = etat.suspendre();
    }

    public void retablir() {
        etat = etat.retablir();
    }

    /** RG-05 : sans caution configurée, ou si l'annonce n'est plus publiée, pas de réservation en ligne. */
    public boolean reservationEnLigne() {
        return caracteristiques.caution() != null && etat.auCatalogue();
    }

    /** EF-18, RG-11 : loyer annuel = loyer mensuel × 12. */
    public MontantFcfa loyerAnnuel() {
        return caracteristiques.loyerMensuel().annuel();
    }

    public UUID id() {
        return id;
    }

    public UUID bailleurId() {
        return bailleurId;
    }

    public Caracteristiques caracteristiques() {
        return caracteristiques;
    }

    public int placesRestantes() {
        return placesRestantes;
    }

    public EtatAnnonce etat() {
        return etat;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public long version() {
        return version;
    }
}
