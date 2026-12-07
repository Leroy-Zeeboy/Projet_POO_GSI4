package fr.logecampus.maintenance.domaine;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import fr.logecampus.maintenance.domaine.etat.EtatIncident;
import fr.logecampus.maintenance.domaine.etat.Recu;

/**
 * Incident signalé par un locataire à bail actif (EF-44 à EF-48, RG-13).
 * Les transitions sont déléguées à l'état courant (patron State).
 */
public class Incident {

    private final String id;
    private final String bailId;
    private final String logementId;
    private final String bailleurId;
    private final String locataireId;
    private final TypeIncident type;
    private final String description;
    private final String photoCle;
    private final Instant dateSignalement;
    private final List<EvenementHistorique> historique;
    private EtatIncident etat;
    private String reponseBailleur;
    private Instant dateIntervention;
    private Instant dateResolution;
    private Instant dateConfirmation;

    @SuppressWarnings("java:S107")
    public Incident(String id, BailActif bail, String locataireId, TypeIncident type, String description,
            String photoCle, Instant dateSignalement, StatutIncident statut, String reponseBailleur,
            Instant dateIntervention, Instant dateResolution, Instant dateConfirmation,
            List<EvenementHistorique> historique) {
        this.id = Objects.requireNonNull(id, "id");
        Objects.requireNonNull(bail, "bail");
        this.bailId = bail.bailId();
        this.logementId = bail.logementId();
        this.bailleurId = bail.bailleurId();
        this.locataireId = Objects.requireNonNull(locataireId, "locataireId");
        this.type = Objects.requireNonNull(type, "type");
        this.description = Objects.requireNonNull(description, "description");
        this.photoCle = photoCle;
        this.dateSignalement = Objects.requireNonNull(dateSignalement, "dateSignalement");
        this.etat = EtatIncident.depuis(Objects.requireNonNull(statut, "statut"));
        this.reponseBailleur = reponseBailleur;
        this.dateIntervention = dateIntervention;
        this.dateResolution = dateResolution;
        this.dateConfirmation = dateConfirmation;
        this.historique = new ArrayList<>(historique == null ? List.of() : historique);
    }

    /** Nouveau signalement : statut « Reçu ». */
    public static Incident signaler(String id, BailActif bail, String locataireId, TypeIncident type,
            String description, String photoCle, Instant maintenant) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("La description de l'incident est obligatoire.");
        }
        return new Incident(id, bail, locataireId, type, description.strip(), photoCle, maintenant,
                new Recu().statut(), null, null, null, null,
                List.of(new EvenementHistorique(StatutIncident.RECU, maintenant, null)));
    }

    /** Réponse du bailleur et planification (EF-45). */
    public void planifier(String reponse, Instant dateIntervention, Instant maintenant) {
        if (reponse == null || reponse.isBlank()) {
            throw new IllegalArgumentException("La réponse au locataire est obligatoire.");
        }
        changer(etat.planifier(), maintenant, reponse.strip());
        this.reponseBailleur = reponse.strip();
        this.dateIntervention = dateIntervention;
        this.dateResolution = null;
    }

    public void resoudre(String reponse, Instant maintenant) {
        String commentaire = reponse == null || reponse.isBlank() ? null : reponse.strip();
        changer(etat.resoudre(), maintenant, commentaire);
        if (commentaire != null) {
            this.reponseBailleur = commentaire;
        }
        this.dateResolution = maintenant;
    }

    /** Confirmation du locataire : clôture et fin de la mesure du délai (EF-46). */
    public void confirmer(Instant maintenant) {
        changer(etat.confirmer(), maintenant, null);
        this.dateConfirmation = maintenant;
    }

    /** Réouverture d'un incident non résolu (EF-48). */
    public void rouvrir(String motif, Instant maintenant) {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif de la réouverture est obligatoire.");
        }
        changer(etat.rouvrir(), maintenant, motif.strip());
        this.dateResolution = null;
    }

    /** Délai de traitement : du signalement à la confirmation du locataire (EF-46). */
    public Optional<Duration> delaiTraitement() {
        return Optional.ofNullable(dateConfirmation).map(fin -> Duration.between(dateSignalement, fin));
    }

    public boolean estLocataire(String utilisateurId) {
        return locataireId.equals(utilisateurId);
    }

    public boolean estBailleur(String utilisateurId) {
        return bailleurId.equals(utilisateurId);
    }

    public boolean ouvert() {
        return etat.ouvert();
    }

    private void changer(EtatIncident suivant, Instant maintenant, String commentaire) {
        this.etat = suivant;
        historique.add(new EvenementHistorique(suivant.statut(), maintenant, commentaire));
    }

    public String id() {
        return id;
    }

    public String bailId() {
        return bailId;
    }

    public String logementId() {
        return logementId;
    }

    public String bailleurId() {
        return bailleurId;
    }

    public String locataireId() {
        return locataireId;
    }

    public TypeIncident type() {
        return type;
    }

    public String description() {
        return description;
    }

    public Optional<String> photoCle() {
        return Optional.ofNullable(photoCle);
    }

    public StatutIncident statut() {
        return etat.statut();
    }

    public Optional<String> reponseBailleur() {
        return Optional.ofNullable(reponseBailleur);
    }

    public Optional<Instant> dateIntervention() {
        return Optional.ofNullable(dateIntervention);
    }

    public Instant dateSignalement() {
        return dateSignalement;
    }

    public Optional<Instant> dateResolution() {
        return Optional.ofNullable(dateResolution);
    }

    public Optional<Instant> dateConfirmation() {
        return Optional.ofNullable(dateConfirmation);
    }

    public List<EvenementHistorique> historique() {
        return List.copyOf(historique);
    }
}
