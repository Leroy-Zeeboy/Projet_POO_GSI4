package fr.logecampus.cite.domaine.session;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.cite.domaine.classement.Criteres;
import fr.logecampus.commun.argent.MontantFcfa;

/**
 * Session de candidatures d'une résidence pour une année académique (EF-49).
 * Les critères sont publiés dès la création, donc avant l'ouverture (RG-14), et ne changent plus :
 * c'est ce qui rend le classement reproductible.
 */
public final class SessionCandidatures {

    private final UUID id;
    private final String residence;
    private final String anneeAcademique;
    private final int chambresDisponibles;
    private final MontantFcfa caution;
    private final Criteres criteres;
    private final Instant criteresPubliesLe;
    private EtatSession etat;
    private Instant ouverteLe;
    private Instant clotureeLe;
    private Instant listeValideeLe;

    @SuppressWarnings("java:S107")
    private SessionCandidatures(UUID id, String residence, String anneeAcademique, int chambresDisponibles,
            MontantFcfa caution, Criteres criteres, Instant criteresPubliesLe, EtatSession etat) {
        if (chambresDisponibles < 1) {
            throw new IllegalArgumentException("Une session offre au moins une chambre.");
        }
        this.id = Objects.requireNonNull(id, "id");
        this.residence = Objects.requireNonNull(residence, "residence");
        this.anneeAcademique = Objects.requireNonNull(anneeAcademique, "anneeAcademique");
        this.chambresDisponibles = chambresDisponibles;
        this.caution = Objects.requireNonNull(caution, "caution");
        this.criteres = Objects.requireNonNull(criteres, "criteres");
        this.criteresPubliesLe = Objects.requireNonNull(criteresPubliesLe, "criteresPubliesLe");
        this.etat = Objects.requireNonNull(etat, "etat");
    }

    public static SessionCandidatures creer(UUID id, String residence, String anneeAcademique, int chambresDisponibles,
            MontantFcfa caution, Criteres criteres, Instant maintenant) {
        return new SessionCandidatures(id, residence, anneeAcademique, chambresDisponibles, caution, criteres,
                maintenant, EtatSession.FERMEE);
    }

    @SuppressWarnings("java:S107")
    public static SessionCandidatures reconstituer(UUID id, String residence, String anneeAcademique,
            int chambresDisponibles, MontantFcfa caution, Criteres criteres, Instant criteresPubliesLe,
            EtatSession etat, Instant ouverteLe, Instant clotureeLe, Instant listeValideeLe) {
        SessionCandidatures s = new SessionCandidatures(id, residence, anneeAcademique, chambresDisponibles, caution,
                criteres, criteresPubliesLe, etat);
        s.ouverteLe = ouverteLe;
        s.clotureeLe = clotureeLe;
        s.listeValideeLe = listeValideeLe;
        return s;
    }

    public void ouvrir(Instant maintenant) {
        etat = etat.ouvrir();
        ouverteLe = maintenant;
    }

    public void cloturer(Instant maintenant) {
        etat = etat.cloturer();
        clotureeLe = maintenant;
    }

    public void validerListe(Instant maintenant) {
        etat = etat.validerListe();
        listeValideeLe = maintenant;
    }

    public void verifierDepotPossible() {
        etat.verifierDepotPossible();
    }

    public void verifierAttributionPossible() {
        etat.verifierAttributionPossible();
    }

    public UUID id() {
        return id;
    }

    public String residence() {
        return residence;
    }

    public String anneeAcademique() {
        return anneeAcademique;
    }

    public int chambresDisponibles() {
        return chambresDisponibles;
    }

    public MontantFcfa caution() {
        return caution;
    }

    public Criteres criteres() {
        return criteres;
    }

    public Instant criteresPubliesLe() {
        return criteresPubliesLe;
    }

    public EtatSession etat() {
        return etat;
    }

    public Instant ouverteLe() {
        return ouverteLe;
    }

    public Instant clotureeLe() {
        return clotureeLe;
    }

    public Instant listeValideeLe() {
        return listeValideeLe;
    }
}
