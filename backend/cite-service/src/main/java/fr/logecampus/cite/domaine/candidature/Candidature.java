package fr.logecampus.cite.domaine.candidature;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.cite.domaine.classement.CandidatAClasser;
import fr.logecampus.cite.domaine.classement.SituationSociale;

/** Candidature d'un étudiant à une session de cité (EF-50 à 55). */
public final class Candidature {

    private final UUID id;
    private final UUID sessionId;
    private final String etudiantId;
    private final String matricule;
    private final NiveauEtude niveau;
    private final boolean inscriptionActive;
    private final int eloignementKm;
    private final SituationSociale situationSociale;
    private final List<String> pieces;
    private EtatCandidature etat;
    private Instant deposeeLe;
    private Integer rang;
    private Integer score;
    private String chambre;
    private Instant dateLimiteAcceptation;
    private Instant accepteeLe;
    private String motifRejet;

    private Candidature(UUID id, UUID sessionId, String etudiantId, String matricule, NiveauEtude niveau,
            boolean inscriptionActive, int eloignementKm, SituationSociale situationSociale, List<String> pieces,
            EtatCandidature etat) {
        this.id = Objects.requireNonNull(id, "id");
        this.sessionId = Objects.requireNonNull(sessionId, "sessionId");
        this.etudiantId = Objects.requireNonNull(etudiantId, "etudiantId");
        this.matricule = Objects.requireNonNull(matricule, "matricule");
        this.niveau = Objects.requireNonNull(niveau, "niveau");
        this.situationSociale = Objects.requireNonNull(situationSociale, "situationSociale");
        if (eloignementKm < 0) {
            throw new IllegalArgumentException("L'éloignement ne peut pas être négatif.");
        }
        this.inscriptionActive = inscriptionActive;
        this.eloignementKm = eloignementKm;
        this.pieces = new ArrayList<>(pieces);
        this.etat = Objects.requireNonNull(etat, "etat");
    }

    public static Candidature nouvelle(UUID id, UUID sessionId, String etudiantId, String matricule,
            NiveauEtude niveau, boolean inscriptionActive, int eloignementKm, SituationSociale situationSociale) {
        return new Candidature(id, sessionId, etudiantId, matricule, niveau, inscriptionActive, eloignementKm,
                situationSociale, List.of(), EtatCandidature.A_COMPLETER);
    }

    /** Recharge une candidature persistée, sans repasser par les transitions. */
    @SuppressWarnings("java:S107")
    public static Candidature reconstituer(UUID id, UUID sessionId, String etudiantId, String matricule,
            NiveauEtude niveau, boolean inscriptionActive, int eloignementKm, SituationSociale situationSociale,
            List<String> pieces, EtatCandidature etat, Instant deposeeLe, Integer rang, Integer score, String chambre,
            Instant dateLimiteAcceptation, Instant accepteeLe, String motifRejet) {
        Candidature c = new Candidature(id, sessionId, etudiantId, matricule, niveau, inscriptionActive,
                eloignementKm, situationSociale, pieces, etat);
        c.deposeeLe = deposeeLe;
        c.rang = rang;
        c.score = score;
        c.chambre = chambre;
        c.dateLimiteAcceptation = dateLimiteAcceptation;
        c.accepteeLe = accepteeLe;
        c.motifRejet = motifRejet;
        return c;
    }

    public void ajouterPiece(String cle) {
        etat = etat.ajouterPiece();
        pieces.add(Objects.requireNonNull(cle, "cle"));
    }

    public void deposer(Instant maintenant) {
        if (pieces.isEmpty()) {
            throw new PieceManquanteException();
        }
        etat = etat.deposer();
        deposeeLe = maintenant;
    }

    public void mettreEnEtude() {
        etat = etat.mettreEnEtude();
    }

    /** Fige le rang à la validation de la liste (EF-52) : hors des places, liste d'attente (EF-55). */
    public void fixerRang(int rang, int score, boolean retenue) {
        etat = etat.classer(retenue);
        this.rang = rang;
        this.score = score;
    }

    public void rejeter(String motif) {
        etat = etat.rejeter();
        motifRejet = motif;
    }

    /** EF-53 : attribution d'une chambre avec un délai pour accepter. */
    public void attribuer(String chambre, Instant maintenant, Duration delaiAcceptation) {
        etat = etat.attribuer();
        this.chambre = Objects.requireNonNull(chambre, "chambre");
        this.dateLimiteAcceptation = maintenant.plus(delaiAcceptation);
        this.accepteeLe = null;
    }

    public void accepter(Instant maintenant) {
        EtatCandidature suivant = etat.accepter();
        if (accepteeLe != null) {
            throw suivant.interdit("accepter une seconde fois");
        }
        if (maintenant.isAfter(dateLimiteAcceptation)) {
            throw new DelaiDepasseException();
        }
        etat = suivant;
        accepteeLe = maintenant;
    }

    /** Désistement de l'étudiant ; renvoie la chambre libérée, ou null s'il n'en avait pas. */
    public String desister() {
        etat = etat.desister();
        return chambre;
    }

    /** EF-53, EF-55 : sans acceptation dans le délai, l'attribution vaut désistement. */
    public boolean expirerSiDelaiDepasse(Instant maintenant) {
        if (etat != EtatCandidature.ATTRIBUEE || accepteeLe != null || !maintenant.isAfter(dateLimiteAcceptation)) {
            return false;
        }
        etat = etat.expirer();
        return true;
    }

    public CandidatAClasser pourClassement() {
        return new CandidatAClasser(id, deposeeLe, inscriptionActive, eloignementKm, situationSociale);
    }

    public boolean appartientA(String etudiant) {
        return etudiantId.equals(etudiant);
    }

    public boolean estAcceptee() {
        return etat == EtatCandidature.ATTRIBUEE && accepteeLe != null;
    }

    public UUID id() {
        return id;
    }

    public UUID sessionId() {
        return sessionId;
    }

    public String etudiantId() {
        return etudiantId;
    }

    public String matricule() {
        return matricule;
    }

    public NiveauEtude niveau() {
        return niveau;
    }

    public boolean inscriptionActive() {
        return inscriptionActive;
    }

    public int eloignementKm() {
        return eloignementKm;
    }

    public SituationSociale situationSociale() {
        return situationSociale;
    }

    public List<String> pieces() {
        return List.copyOf(pieces);
    }

    public EtatCandidature etat() {
        return etat;
    }

    public Instant deposeeLe() {
        return deposeeLe;
    }

    public Integer rang() {
        return rang;
    }

    public Integer score() {
        return score;
    }

    public String chambre() {
        return chambre;
    }

    public Instant dateLimiteAcceptation() {
        return dateLimiteAcceptation;
    }

    public Instant accepteeLe() {
        return accepteeLe;
    }

    public String motifRejet() {
        return motifRejet;
    }
}
