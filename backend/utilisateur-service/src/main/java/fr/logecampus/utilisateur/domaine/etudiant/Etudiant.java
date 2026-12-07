package fr.logecampus.utilisateur.domaine.etudiant;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Profil étudiant et statut d'inscription (EF-02, EF-03, EF-07). */
public class Etudiant {

    private final UUID id;
    private String nomComplet;
    private Campus campus;
    private TypeLogement typeLogementPrefere;
    private MontantFcfa budgetMax;
    private EtatInscription etat;
    private String recuNumero;
    private Instant inscritLe;
    private final long version;

    public Etudiant(UUID id, String nomComplet, Campus campus, TypeLogement typeLogementPrefere, MontantFcfa budgetMax,
            EtatInscription etat, String recuNumero, Instant inscritLe, long version) {
        this.id = Objects.requireNonNull(id);
        this.nomComplet = Objects.requireNonNull(nomComplet);
        this.campus = campus;
        this.typeLogementPrefere = typeLogementPrefere;
        this.budgetMax = budgetMax;
        this.etat = Objects.requireNonNull(etat);
        this.recuNumero = recuNumero;
        this.inscritLe = inscritLe;
        this.version = version;
    }

    public static Etudiant nouveau(UUID id, String nomComplet) {
        return new Etudiant(id, nomComplet, null, null, null, EtatInscription.VISITEUR, null, null, 0);
    }

    public void modifierProfil(String nom, Campus nouveauCampus, TypeLogement type, MontantFcfa budget) {
        nomComplet = Objects.requireNonNull(nom);
        campus = nouveauCampus;
        typeLogementPrefere = type;
        budgetMax = budget;
    }

    /** Appelé uniquement sur l'événement paiement.confirme de type INSCRIPTION (RG-01, RG-09). */
    public void confirmerInscription(String numeroRecu, Instant maintenant) {
        if (numeroRecu == null || numeroRecu.isBlank()) {
            throw new IllegalArgumentException("Le reçu d'inscription doit être numéroté (EF-03).");
        }
        etat = etat.paiementConfirme();
        recuNumero = numeroRecu;
        inscritLe = maintenant;
    }

    public boolean estInscrit() {
        return etat == EtatInscription.INSCRIT;
    }

    public UUID id() {
        return id;
    }

    public String nomComplet() {
        return nomComplet;
    }

    public Campus campus() {
        return campus;
    }

    public TypeLogement typeLogementPrefere() {
        return typeLogementPrefere;
    }

    public MontantFcfa budgetMax() {
        return budgetMax;
    }

    public EtatInscription etat() {
        return etat;
    }

    public String recuNumero() {
        return recuNumero;
    }

    public Instant inscritLe() {
        return inscritLe;
    }

    public long version() {
        return version;
    }
}
