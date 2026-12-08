package fr.logecampus.paiement.domaine;

import java.time.Instant;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Paiement Mobile Money d'un étudiant. Son statut n'avance que par les transitions de {@link StatutPaiement}. */
public final class Paiement {

    private final UUID id;
    private final TypePaiement type;
    private final UUID etudiantId;
    private final UUID bailleurId;
    private final UUID logementId;
    private final UUID bailId;
    private final MontantFcfa montant;
    private final MontantFcfa penalite;
    private final Operateur operateur;
    private final String numeroPayeur;
    private final String nomComplet;
    private final PeriodeLoyer periode;
    private final List<YearMonth> moisCouverts;
    private final UUID cleIdempotence;
    private final Instant creeLe;
    private StatutPaiement statut;
    private String referenceOperateur;
    private String quittanceNumero;
    private String motifEchec;
    private Instant traiteLe;

    @SuppressWarnings("java:S107")
    public Paiement(UUID id, TypePaiement type, StatutPaiement statut, UUID etudiantId, UUID bailleurId,
            UUID logementId, UUID bailId, MontantFcfa montant, MontantFcfa penalite, Operateur operateur,
            String numeroPayeur, String nomComplet, PeriodeLoyer periode, List<YearMonth> moisCouverts,
            String referenceOperateur, String quittanceNumero, String motifEchec, UUID cleIdempotence,
            Instant creeLe, Instant traiteLe) {
        this.id = Objects.requireNonNull(id);
        this.type = Objects.requireNonNull(type);
        this.statut = Objects.requireNonNull(statut);
        this.etudiantId = Objects.requireNonNull(etudiantId);
        this.bailleurId = bailleurId;
        this.logementId = logementId;
        this.bailId = bailId;
        this.montant = Objects.requireNonNull(montant);
        this.penalite = penalite == null ? MontantFcfa.ZERO : penalite;
        this.operateur = Objects.requireNonNull(operateur);
        this.numeroPayeur = Objects.requireNonNull(numeroPayeur);
        this.nomComplet = nomComplet;
        this.periode = periode;
        this.moisCouverts = moisCouverts == null ? List.of() : List.copyOf(moisCouverts);
        this.referenceOperateur = referenceOperateur;
        this.quittanceNumero = quittanceNumero;
        this.motifEchec = motifEchec;
        this.cleIdempotence = Objects.requireNonNull(cleIdempotence);
        this.creeLe = Objects.requireNonNull(creeLe);
        this.traiteLe = traiteLe;
        if (montant.equals(MontantFcfa.ZERO)) {
            throw new IllegalArgumentException("Un paiement doit avoir un montant positif");
        }
    }

    /** Rappel signé CONFIRME : seul chemin vers « Confirmé » (RG-09). */
    public void confirmer(String reference, String quittance, Instant le) {
        statut = statut.confirmer();
        referenceOperateur = Objects.requireNonNull(reference);
        quittanceNumero = Objects.requireNonNull(quittance);
        traiteLe = le;
    }

    /** Rappel signé ECHEC : aucun effet financier, aucun reçu. */
    public void echouer(String reference, String motif, Instant le) {
        statut = statut.echouer();
        referenceOperateur = reference;
        motifEchec = motif;
        traiteLe = le;
    }

    public void rembourser() {
        statut = statut.rembourser();
    }

    public UUID id() { return id; }
    public TypePaiement type() { return type; }
    public StatutPaiement statut() { return statut; }
    public UUID etudiantId() { return etudiantId; }
    public UUID bailleurId() { return bailleurId; }
    public UUID logementId() { return logementId; }
    public UUID bailId() { return bailId; }
    public MontantFcfa montant() { return montant; }
    public MontantFcfa penalite() { return penalite; }
    public Operateur operateur() { return operateur; }
    public String numeroPayeur() { return numeroPayeur; }
    public String nomComplet() { return nomComplet; }
    public PeriodeLoyer periode() { return periode; }
    public List<YearMonth> moisCouverts() { return moisCouverts; }
    public String referenceOperateur() { return referenceOperateur; }
    public String quittanceNumero() { return quittanceNumero; }
    public String motifEchec() { return motifEchec; }
    public UUID cleIdempotence() { return cleIdempotence; }
    public Instant creeLe() { return creeLe; }
    public Instant traiteLe() { return traiteLe; }
}
