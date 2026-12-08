package fr.logecampus.bail.domaine.bail;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.bail.domaine.commun.AccesRefuseException;
import fr.logecampus.commun.argent.MontantFcfa;

/** Bail numérique (EF-33, EF-34, EF-39, EF-43 ; RG-07, RG-08). Montants repris du logement par le serveur. */
public class Bail {

    private final UUID id;
    private final UUID logementId;
    private final UUID dossierId;
    private final UUID etudiantId;
    private final UUID bailleurId;
    private final String titreLogement;
    private final MontantFcfa loyerMensuel;
    private final MontantFcfa caution;
    private final int dureeMois;
    private final LocalDate dateDebut;
    private final MontantFcfa penaliteRetard;
    private EtatBail etat;
    private Instant signeEtudiantLe;
    private Instant signeBailleurLe;
    private boolean cautionPayee;
    private Instant actifLe;
    private LocalDate dateEffetResiliation;
    private Instant resiliationDemandeeLe;
    private LocalDate dateSortie;
    private Instant termineLe;
    private final Instant creeLe;
    private final long version;

    public Bail(UUID id, UUID logementId, UUID dossierId, UUID etudiantId, UUID bailleurId, String titreLogement,
            MontantFcfa loyerMensuel, MontantFcfa caution, int dureeMois, LocalDate dateDebut,
            MontantFcfa penaliteRetard, EtatBail etat, Instant signeEtudiantLe, Instant signeBailleurLe,
            boolean cautionPayee, Instant actifLe, LocalDate dateEffetResiliation, Instant resiliationDemandeeLe,
            LocalDate dateSortie, Instant termineLe, Instant creeLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.logementId = Objects.requireNonNull(logementId);
        this.dossierId = Objects.requireNonNull(dossierId);
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.titreLogement = titreLogement;
        this.loyerMensuel = Objects.requireNonNull(loyerMensuel);
        this.caution = Objects.requireNonNull(caution);
        this.dureeMois = dureeMois;
        this.dateDebut = Objects.requireNonNull(dateDebut);
        this.penaliteRetard = Objects.requireNonNull(penaliteRetard);
        this.etat = Objects.requireNonNull(etat);
        this.signeEtudiantLe = signeEtudiantLe;
        this.signeBailleurLe = signeBailleurLe;
        this.cautionPayee = cautionPayee;
        this.actifLe = actifLe;
        this.dateEffetResiliation = dateEffetResiliation;
        this.resiliationDemandeeLe = resiliationDemandeeLe;
        this.dateSortie = dateSortie;
        this.termineLe = termineLe;
        this.creeLe = creeLe;
        this.version = version;
    }

    /** EF-33 : brouillon après acceptation du dossier ; loyer et caution viennent du logement. Sans caution, rien à payer. */
    public static Bail preparer(UUID id, UUID logementId, UUID dossierId, UUID etudiantId, UUID bailleurId,
            String titre, MontantFcfa loyerMensuel, MontantFcfa caution, int dureeMois, LocalDate dateDebut,
            MontantFcfa penalite, Instant maintenant) {
        if (dureeMois < 1) {
            throw new IllegalArgumentException("La durée du bail est d'au moins un mois.");
        }
        return new Bail(id, logementId, dossierId, etudiantId, bailleurId, titre, loyerMensuel, caution, dureeMois,
                dateDebut, penalite, EtatBail.BROUILLON, null, null, caution.valeur() == 0, null, null, null, null, null, maintenant, 0);
    }

    /** Seules les deux parties accèdent au bail. */
    public Partie partie(UUID utilisateur) {
        if (etudiantId.equals(utilisateur)) {
            return Partie.ETUDIANT;
        }
        if (bailleurId.equals(utilisateur)) {
            return Partie.BAILLEUR;
        }
        throw new AccesRefuseException("Seules les parties au bail y ont accès.");
    }

    public void verifierBailleur(UUID utilisateur) {
        if (partie(utilisateur) != Partie.BAILLEUR) {
            throw new AccesRefuseException("Action réservée au bailleur du logement.");
        }
    }

    public void envoyerEnSignature(UUID bailleur) {
        verifierBailleur(bailleur);
        etat = etat.envoyerEnSignature();
    }

    /**
     * EF-34 : signature OTP horodatée de chaque partie. Renvoie vrai quand la seconde signature rend le bail
     * « Signé par les deux parties » ; il devient actif si la caution est déjà payée (RG-08).
     */
    public boolean signer(UUID utilisateur, Instant horodatage) {
        Partie partie = partie(utilisateur);
        etat = etat.signer();
        if (partie == Partie.ETUDIANT) {
            if (signeEtudiantLe != null) {
                throw etat.interdit("signer une seconde fois");
            }
            signeEtudiantLe = horodatage;
        } else {
            if (signeBailleurLe != null) {
                throw etat.interdit("signer une seconde fois");
            }
            signeBailleurLe = horodatage;
        }
        if (signeEtudiantLe == null || signeBailleurLe == null) {
            return false;
        }
        etat = etat.signaturesCompletes();
        if (cautionPayee) {
            activer(horodatage);
        }
        return true;
    }

    /** Caution payée (réservation convertie ou paiement.confirme CAUTION) ; active un bail signé (RG-08). */
    public void enregistrerCautionPayee(Instant maintenant) {
        cautionPayee = true;
        if (etat == EtatBail.SIGNE) {
            activer(maintenant);
        }
    }

    private void activer(Instant maintenant) {
        etat = etat.activer();
        actifLe = maintenant;
    }

    /** loyer.en-retard (EF-39). */
    public void passerEnRetard() {
        etat = etat.passerEnRetard();
    }

    /** loyer.paye : retour à « Actif ». Renvoie vrai si le bail était en retard. */
    public boolean regulariser() {
        if (etat != EtatBail.EN_RETARD) {
            return false;
        }
        etat = etat.regulariser();
        return true;
    }

    /**
     * EF-43 : résiliation anticipée avec préavis. La sortie a lieu au plus tôt à la fin du préavis ;
     * elle est ensuite constatée par l'état des lieux de sortie et la fin du bail.
     */
    public void demanderResiliation(UUID utilisateur, LocalDate dateSouhaitee, LocalDate aujourdhui, Period preavis,
            Instant maintenant) {
        partie(utilisateur);
        etat = etat.demanderResiliation();
        LocalDate auPlusTot = aujourdhui.plus(preavis);
        dateEffetResiliation = dateSouhaitee == null || dateSouhaitee.isBefore(auPlusTot) ? auPlusTot : dateSouhaitee;
        resiliationDemandeeLe = maintenant;
    }

    /** Fin du bail à la sortie : « Résilié » si une résiliation anticipée a été demandée, sinon « Terminé ». */
    public void terminer(LocalDate sortie, Instant maintenant) {
        if (dateEffetResiliation != null && sortie.isBefore(dateEffetResiliation)) {
            throw new IllegalArgumentException("La sortie ne peut précéder la fin du préavis (" + dateEffetResiliation + ").");
        }
        etat = dateEffetResiliation != null ? etat.resilier() : etat.terminer();
        dateSortie = sortie;
        termineLe = maintenant;
    }

    public MontantFcfa loyerAnnuel() {
        return loyerMensuel.annuel();
    }

    public UUID id() {
        return id;
    }

    public UUID logementId() {
        return logementId;
    }

    public UUID dossierId() {
        return dossierId;
    }

    public UUID etudiantId() {
        return etudiantId;
    }

    public UUID bailleurId() {
        return bailleurId;
    }

    public String titreLogement() {
        return titreLogement;
    }

    public MontantFcfa loyerMensuel() {
        return loyerMensuel;
    }

    public MontantFcfa caution() {
        return caution;
    }

    public int dureeMois() {
        return dureeMois;
    }

    public LocalDate dateDebut() {
        return dateDebut;
    }

    public MontantFcfa penaliteRetard() {
        return penaliteRetard;
    }

    public EtatBail etat() {
        return etat;
    }

    public Instant signeEtudiantLe() {
        return signeEtudiantLe;
    }

    public Instant signeBailleurLe() {
        return signeBailleurLe;
    }

    public boolean cautionPayee() {
        return cautionPayee;
    }

    public Instant actifLe() {
        return actifLe;
    }

    public LocalDate dateEffetResiliation() {
        return dateEffetResiliation;
    }

    public Instant resiliationDemandeeLe() {
        return resiliationDemandeeLe;
    }

    public LocalDate dateSortie() {
        return dateSortie;
    }

    public Instant termineLe() {
        return termineLe;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public long version() {
        return version;
    }
}
