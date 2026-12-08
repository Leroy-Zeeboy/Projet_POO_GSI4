package fr.logecampus.bail.domaine.dossier;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.bail.domaine.commun.AccesRefuseException;

/**
 * Dossier de location (EF-28, EF-29). Le contact est le téléphone de l'ÉTUDIANT, transmis au seul bailleur
 * de l'annonce ; aucun téléphone de bailleur n'existe dans ce service (RG-02).
 */
public class Dossier {

    private final UUID id;
    private final UUID logementId;
    private final UUID bailleurId;
    private final UUID etudiantId;
    private final String nomEtudiant;
    private final String titreLogement;
    private final String contactEtudiant;
    private final LocalDate dateEntreeSouhaitee;
    private final String message;
    private EtatDossier etat;
    private String motifDecision;
    private final Instant creeLe;
    private Instant decideLe;
    private final long version;

    public Dossier(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String nomEtudiant, String titreLogement,
            String contactEtudiant, LocalDate dateEntreeSouhaitee, String message, EtatDossier etat,
            String motifDecision, Instant creeLe, Instant decideLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.logementId = Objects.requireNonNull(logementId);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.nomEtudiant = nomEtudiant;
        this.titreLogement = titreLogement;
        this.contactEtudiant = Objects.requireNonNull(contactEtudiant);
        this.dateEntreeSouhaitee = Objects.requireNonNull(dateEntreeSouhaitee);
        this.message = message;
        this.etat = Objects.requireNonNull(etat);
        this.motifDecision = motifDecision;
        this.creeLe = creeLe;
        this.decideLe = decideLe;
        this.version = version;
    }

    public static Dossier deposer(UUID id, UUID logementId, UUID bailleurId, UUID etudiantId, String nomEtudiant,
            String titre, String contact, LocalDate dateEntree, String message, Instant maintenant) {
        return new Dossier(id, logementId, bailleurId, etudiantId, nomEtudiant, titre, contact, dateEntree, message,
                EtatDossier.DEPOSE, null, maintenant, null, 0);
    }

    public void decider(UUID bailleur, DecisionDossier decision, String motif, Instant maintenant) {
        verifierBailleur(bailleur);
        etat = switch (decision) {
            case ACCEPTER -> etat.accepter();
            case REFUSER -> etat.refuser();
            case DEMANDER_PIECES -> etat.demanderPieces();
        };
        motifDecision = motif;
        decideLe = maintenant;
    }

    public void preparerBail(UUID bailleur) {
        verifierBailleur(bailleur);
        etat = etat.preparerBail();
    }

    public void verifierBailleur(UUID bailleur) {
        if (!bailleurId.equals(bailleur)) {
            throw new AccesRefuseException("Seul le bailleur de l'annonce traite ce dossier.");
        }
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

    public String nomEtudiant() {
        return nomEtudiant;
    }

    public String titreLogement() {
        return titreLogement;
    }

    public String contactEtudiant() {
        return contactEtudiant;
    }

    public LocalDate dateEntreeSouhaitee() {
        return dateEntreeSouhaitee;
    }

    public String message() {
        return message;
    }

    public EtatDossier etat() {
        return etat;
    }

    public String motifDecision() {
        return motifDecision;
    }

    public Instant creeLe() {
        return creeLe;
    }

    public Instant decideLe() {
        return decideLe;
    }

    public long version() {
        return version;
    }
}
