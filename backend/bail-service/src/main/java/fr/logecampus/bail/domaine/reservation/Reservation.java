package fr.logecampus.bail.domaine.reservation;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Réservation d'un logement par versement de la caution fixée par le bailleur (EF-30). */
public class Reservation {

    private final UUID id;
    private final UUID logementId;
    private final UUID bailleurId;
    private final UUID etudiantId;
    private final String titreLogement;
    private final MontantFcfa caution;
    private EtatReservation etat;
    private UUID paiementId;
    private Instant confirmeLe;
    private Instant expireLe;
    private MotifAnnulation motifAnnulation;
    private final Instant creeLe;
    private final long version;

    public Reservation(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String titreLogement,
            MontantFcfa caution, EtatReservation etat, UUID paiementId, Instant confirmeLe, Instant expireLe,
            MotifAnnulation motifAnnulation, Instant creeLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.logementId = Objects.requireNonNull(logementId);
        this.bailleurId = bailleurId;
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.titreLogement = titreLogement;
        this.caution = Objects.requireNonNull(caution);
        this.etat = Objects.requireNonNull(etat);
        this.paiementId = paiementId;
        this.confirmeLe = confirmeLe;
        this.expireLe = expireLe;
        this.motifAnnulation = motifAnnulation;
        this.creeLe = creeLe;
        this.version = version;
    }

    /** RG-05 : la caution vient du logement (jamais du client) et doit être configurée. */
    public static Reservation ouvrir(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String titre,
            MontantFcfa caution, Instant maintenant) {
        if (caution == null || caution.valeur() == 0) {
            throw new IllegalArgumentException("Sans caution configurée, la réservation en ligne n'est pas proposée.");
        }
        return new Reservation(id, logementId, bailleurId, etudiantId, titre, caution,
                EtatReservation.EN_ATTENTE_PAIEMENT, null, null, null, null, maintenant, 0);
    }

    /**
     * Paiement de la caution confirmé par l'opérateur. Sans délai (null), la réservation n'expire pas ;
     * sinon elle expire au bout du délai si le bail n'est pas signé (RG-06).
     */
    public void confirmer(UUID paiement, Instant maintenant, Duration delaiExpiration) {
        etat = etat.confirmer();
        paiementId = Objects.requireNonNull(paiement);
        confirmeLe = maintenant;
        expireLe = delaiExpiration == null ? null : maintenant.plus(delaiExpiration);
    }

    /** Vrai si la réservation confirmée a atteint son échéance sans signature du bail. */
    public boolean estEchue(Instant maintenant) {
        return etat == EtatReservation.CONFIRMEE && expireLe != null && !maintenant.isBefore(expireLe);
    }

    /** Fait expirer la réservation si elle est échue ; renvoie vrai si elle vient d'expirer. */
    public boolean expirerSiEchue(Instant maintenant) {
        if (!estEchue(maintenant)) {
            return false;
        }
        etat = etat.expirer();
        motifAnnulation = MotifAnnulation.EXPIREE;
        return true;
    }

    public void annuler(MotifAnnulation motif) {
        etat = etat.annuler();
        motifAnnulation = Objects.requireNonNull(motif);
    }

    /** RG-08 : la caution payée accompagne le bail signé. */
    public void convertirEnBail() {
        etat = etat.convertirEnBail();
    }

    public boolean estConfirmee() {
        return etat == EtatReservation.CONFIRMEE;
    }

    public UUID id() {
        return id;
    }

    public UUID logementId() {
        return logementId;
    }

    public UUID bailleurId() {
        return bailleurId;
    }

    public UUID etudiantId() {
        return etudiantId;
    }

    public String titreLogement() {
        return titreLogement;
    }

    public MontantFcfa caution() {
        return caution;
    }

    public EtatReservation etat() {
        return etat;
    }

    public UUID paiementId() {
        return paiementId;
    }

    public Instant confirmeLe() {
        return confirmeLe;
    }

    public Instant expireLe() {
        return expireLe;
    }

    public MotifAnnulation motifAnnulation() {
        return motifAnnulation;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public long version() {
        return version;
    }
}
