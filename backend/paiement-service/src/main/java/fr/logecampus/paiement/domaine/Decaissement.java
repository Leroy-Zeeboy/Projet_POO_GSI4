package fr.logecampus.paiement.domaine;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.commun.argent.MontantFcfa;

/** Sortie d'argent vers un numéro Mobile Money (retrait, remboursement ou restitution de caution). */
public final class Decaissement {

    private final UUID id;
    private final NatureDecaissement nature;
    private final UUID beneficiaireId;
    private final UUID bailleurId;
    private final UUID logementId;
    private final UUID bailId;
    private final UUID paiementId;
    private final MontantFcfa montant;
    private final Operateur operateur;
    private final String numero;
    private final UUID cleIdempotence;
    private final Instant demandeLe;
    private StatutDecaissement statut;
    private String referenceOperateur;
    private String motifEchec;
    private Instant traiteLe;

    @SuppressWarnings("java:S107")
    public Decaissement(UUID id, NatureDecaissement nature, StatutDecaissement statut, UUID beneficiaireId,
            UUID bailleurId, UUID logementId, UUID bailId, UUID paiementId, MontantFcfa montant, Operateur operateur,
            String numero, String referenceOperateur, String motifEchec, UUID cleIdempotence, Instant demandeLe,
            Instant traiteLe) {
        this.id = Objects.requireNonNull(id);
        this.nature = Objects.requireNonNull(nature);
        this.statut = Objects.requireNonNull(statut);
        this.beneficiaireId = Objects.requireNonNull(beneficiaireId);
        this.bailleurId = Objects.requireNonNull(bailleurId);
        this.logementId = logementId;
        this.bailId = bailId;
        this.paiementId = paiementId;
        this.montant = Objects.requireNonNull(montant);
        this.operateur = Objects.requireNonNull(operateur);
        this.numero = Objects.requireNonNull(numero);
        this.referenceOperateur = referenceOperateur;
        this.motifEchec = motifEchec;
        this.cleIdempotence = Objects.requireNonNull(cleIdempotence);
        this.demandeLe = Objects.requireNonNull(demandeLe);
        this.traiteLe = traiteLe;
        if (montant.equals(MontantFcfa.ZERO)) {
            throw new IllegalArgumentException("Un décaissement doit avoir un montant positif");
        }
    }

    public void confirmer(String reference, Instant le) {
        statut = statut.confirmer();
        referenceOperateur = Objects.requireNonNull(reference);
        traiteLe = le;
    }

    public void echouer(String reference, String motif, Instant le) {
        statut = statut.echouer();
        referenceOperateur = reference;
        motifEchec = motif;
        traiteLe = le;
    }

    /**
     * Écriture passée dès la demande : le solde virtuel du bailleur est débité tout de suite,
     * pour qu'un second retrait ne puisse pas dépenser le même argent.
     */
    public Ecriture ecritureDeDemande() {
        return Ecriture.bailleur(Sens.DEBIT, NatureEcriture.de(nature), montant, bailleurId, logementId, id.toString());
    }

    /** Confirmation de l'opérateur : l'argent quitte le compte de collecte. */
    public Ecriture ecritureDeConfirmation() {
        return Ecriture.collecte(Sens.DEBIT, NatureEcriture.de(nature), montant, bailleurId, logementId,
                referenceOperateur, id.toString());
    }

    /** Échec de l'opérateur : écriture inverse qui recrédite le solde virtuel. */
    public Ecriture ecritureDAnnulation() {
        NatureEcriture inverse = nature == NatureDecaissement.RETRAIT ? NatureEcriture.RETRAIT_ANNULE : NatureEcriture.de(nature);
        return Ecriture.bailleur(Sens.CREDIT, inverse, montant, bailleurId, logementId, id.toString());
    }

    public UUID id() { return id; }
    public NatureDecaissement nature() { return nature; }
    public StatutDecaissement statut() { return statut; }
    public UUID beneficiaireId() { return beneficiaireId; }
    public UUID bailleurId() { return bailleurId; }
    public UUID logementId() { return logementId; }
    public UUID bailId() { return bailId; }
    public UUID paiementId() { return paiementId; }
    public MontantFcfa montant() { return montant; }
    public Operateur operateur() { return operateur; }
    public String numero() { return numero; }
    public String referenceOperateur() { return referenceOperateur; }
    public String motifEchec() { return motifEchec; }
    public UUID cleIdempotence() { return cleIdempotence; }
    public Instant demandeLe() { return demandeLe; }
    public Instant traiteLe() { return traiteLe; }
}
