package fr.logecampus.utilisateur.domaine.bailleur;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

import fr.logecampus.utilisateur.domaine.commun.NumeroMasque;

/** Compte bailleur (EF-05, EF-06, EF-56, EF-58). Identifiant = « sub » Keycloak. */
public class Bailleur {

    private final UUID id;
    private IdentiteBailleur identite;
    private EtatBailleur etat;
    private String motifDecision;
    private Instant soumisLe;
    private Instant decideLe;
    private UUID decidePar;
    private final long version;

    public Bailleur(UUID id, IdentiteBailleur identite, EtatBailleur etat, String motifDecision, Instant soumisLe,
            Instant decideLe, UUID decidePar, long version) {
        this.id = Objects.requireNonNull(id);
        this.identite = Objects.requireNonNull(identite);
        this.etat = Objects.requireNonNull(etat);
        this.motifDecision = motifDecision;
        this.soumisLe = Objects.requireNonNull(soumisLe);
        this.decideLe = decideLe;
        this.decidePar = decidePar;
        this.version = version;
    }

    /** Nouveau compte, en attente de validation (EF-06). */
    public static Bailleur inscrire(UUID id, IdentiteBailleur identite, Instant maintenant) {
        return new Bailleur(id, identite, EtatBailleur.EN_ATTENTE, null, maintenant, null, null, 0);
    }

    public void decider(DecisionAdministrateur decision, String motif, UUID administrateur, Instant maintenant) {
        if (decision.exigeMotif() && (motif == null || motif.isBlank())) {
            throw new IllegalArgumentException("Un motif est obligatoire pour demander une correction ou refuser.");
        }
        etat = switch (decision) {
            case VALIDER -> etat.valider();
            case DEMANDER_CORRECTION -> etat.demanderCorrection();
            case REFUSER -> etat.refuser();
        };
        motifDecision = decision.exigeMotif() ? motif : null;
        decideLe = maintenant;
        decidePar = administrateur;
    }

    /** Après une correction demandée, le bailleur corrige et soumet à nouveau (EF-06). */
    public void soumettreANouveau(IdentiteBailleur corrigee, Instant maintenant) {
        etat = etat.soumettreANouveau();
        identite = Objects.requireNonNull(corrigee);
        soumisLe = maintenant;
        decideLe = null;
        decidePar = null;
    }

    /** EF-58, RG-16 : ses annonces sortent du catalogue, les baux en cours restent honorés. */
    public void suspendre(String motif, UUID administrateur, Instant maintenant) {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Un motif est obligatoire pour suspendre un bailleur.");
        }
        etat = etat.suspendre();
        motifDecision = motif;
        decideLe = maintenant;
        decidePar = administrateur;
    }

    public boolean peutPublier() {
        return etat.peutPublier();
    }

    public String numeroRetraitMasque() {
        return NumeroMasque.masquer(identite.telephoneRetrait());
    }

    public UUID id() {
        return id;
    }

    public IdentiteBailleur identite() {
        return identite;
    }

    public EtatBailleur etat() {
        return etat;
    }

    public String motifDecision() {
        return motifDecision;
    }

    public Instant soumisLe() {
        return soumisLe;
    }

    public Instant decideLe() {
        return decideLe;
    }

    public UUID decidePar() {
        return decidePar;
    }

    public long version() {
        return version;
    }
}
