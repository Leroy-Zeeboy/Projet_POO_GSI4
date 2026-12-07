package fr.logecampus.paiement.application;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.AppelLoyer;
import fr.logecampus.paiement.domaine.ConditionsLogements;
import fr.logecampus.paiement.domaine.Echeancier;
import fr.logecampus.paiement.domaine.OperateurMobileMoney;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.ReglesRetard;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.domaine.TypePaiement;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository.BailSuivi;
import fr.logecampus.paiement.infrastructure.persistance.PaiementRepository;

/** Lancement et consultation des paiements de l'étudiant (EF-02, EF-30, EF-35 à EF-38). */
@Service
public class ServicePaiements {

    private final PaiementRepository paiements;
    private final BailSuiviRepository baux;
    private final ConditionsLogements conditions;
    private final OperateurMobileMoney operateur;
    private final ProprietesPaiement proprietes;
    private final Journal journal;
    private final Clock horloge;

    public ServicePaiements(PaiementRepository paiements, BailSuiviRepository baux, ConditionsLogements conditions,
            OperateurMobileMoney operateur, ProprietesPaiement proprietes, Journal journal, Clock horloge) {
        this.paiements = paiements;
        this.baux = baux;
        this.conditions = conditions;
        this.operateur = operateur;
        this.proprietes = proprietes;
        this.journal = journal;
        this.horloge = horloge;
    }

    /**
     * Crée le paiement EN_ATTENTE puis lance la collecte. Si l'opérateur refuse la demande,
     * la transaction est annulée : aucun paiement n'existe et l'étudiant peut réessayer.
     */
    @Transactional
    public Resultat<Paiement> creer(UUID etudiantId, DemandePaiement demande, UUID cle) {
        Optional<Paiement> existant = paiements.parCleIdempotence(etudiantId, cle);
        if (existant.isPresent()) {
            if (existant.get().type() != demande.type()) {
                throw new ConflitException("Cette clé d'idempotence a déjà servi pour une autre demande.");
            }
            return new Resultat<>(existant.get(), false);
        }
        Paiement paiement = switch (demande.type()) {
            case INSCRIPTION -> inscription(etudiantId, demande, cle);
            case CAUTION -> caution(etudiantId, demande, cle);
            case LOYER -> loyer(etudiantId, demande, cle);
        };
        try {
            paiements.inserer(paiement);
        } catch (DuplicateKeyException e) {
            throw new ConflitException("Un paiement identique est déjà en cours.");
        }
        operateur.collecter(paiement.operateur(), paiement.id().toString(), paiement.montant(), paiement.numeroPayeur());
        journal.tracer("PAIEMENT_DEMANDE", etudiantId.toString(), paiement.id(), paiement.montant(),
                paiement.type() + " " + paiement.operateur());
        return new Resultat<>(paiement, true);
    }

    private Paiement inscription(UUID etudiantId, DemandePaiement d, UUID cle) {
        if (d.nomComplet() == null || d.nomComplet().isBlank()) {
            throw new IllegalArgumentException("Le nom complet est obligatoire pour l'inscription.");
        }
        paiements.inscriptionActive(etudiantId).ifPresent(p -> {
            throw new ConflitException(p.statut() == StatutPaiement.CONFIRME
                    ? "Votre inscription est déjà confirmée."
                    : "Une inscription est déjà en attente de confirmation.", p.id());
        });
        return nouveau(etudiantId, d, cle, proprietes.montantInscription(), MontantFcfa.ZERO, null, null, null,
                List.of());
    }

    private Paiement caution(UUID etudiantId, DemandePaiement d, UUID cle) {
        if (d.logementId() == null) {
            throw new IllegalArgumentException("Le logement est obligatoire pour une caution.");
        }
        ConditionsLogements.Conditions c = conditions.lire(d.logementId())
                .orElseThrow(() -> new IntrouvableException("Logement introuvable."));
        if (c.caution() == null || c.caution().equals(MontantFcfa.ZERO)) {
            throw new ConflitException("Ce logement n'a pas de caution : la réservation en ligne n'est pas proposée.");
        }
        if (d.bailId() == null && !c.reservable()) {
            throw new ConflitException("Ce logement n'est plus disponible à la réservation.");
        }
        paiements.cautionActive(etudiantId, d.logementId()).ifPresent(p -> {
            throw new ConflitException("La caution de ce logement est déjà payée ou en attente.", p.id());
        });
        return nouveau(etudiantId, d, cle, c.caution(), MontantFcfa.ZERO, c.bailleurId(), d.logementId(), d.bailId(),
                List.of());
    }

    private Paiement loyer(UUID etudiantId, DemandePaiement d, UUID cle) {
        if (d.bailId() == null || d.periode() == null) {
            throw new IllegalArgumentException("Le bail et la période sont obligatoires pour un loyer.");
        }
        BailSuivi bail = baux.trouver(d.bailId()).orElseThrow(() -> new IntrouvableException("Bail introuvable."));
        if (!bail.etudiantId().equals(etudiantId)) {
            throw new AccesInterditException("Ce bail n'est pas le vôtre.");
        }
        if (bail.termine()) {
            throw new ConflitException("Ce bail est terminé.");
        }
        AppelLoyer appel;
        try {
            appel = Echeancier.appel(baux.echeances(bail.bailId()), d.periode(), aujourdhui(),
                    new ReglesRetard(proprietes.delaiGraceJours()), bail.penaliteRetard());
        } catch (IllegalStateException e) {
            throw new ConflitException(e.getMessage());
        }
        return nouveau(etudiantId, d, cle, appel.total(), appel.penalite(), bail.bailleurId(), bail.logementId(),
                bail.bailId(), appel.moisCouverts());
    }

    private Paiement nouveau(UUID etudiantId, DemandePaiement d, UUID cle, MontantFcfa montant, MontantFcfa penalite,
            UUID bailleurId, UUID logementId, UUID bailId, List<java.time.YearMonth> mois) {
        return new Paiement(UUID.randomUUID(), d.type(), StatutPaiement.EN_ATTENTE, etudiantId, bailleurId, logementId,
                bailId, montant, penalite, d.operateur(), d.numeroPayeur(), d.nomComplet(),
                d.type() == TypePaiement.LOYER ? d.periode() : null, mois, null, null, null, cle,
                Instant.now(horloge), null);
    }

    @Transactional(readOnly = true)
    public Paiement lire(UUID etudiantId, UUID paiementId) {
        Paiement p = paiements.trouver(paiementId).orElseThrow(() -> new IntrouvableException("Paiement introuvable."));
        if (!Objects.equals(p.etudiantId(), etudiantId)) {
            throw new AccesInterditException("Ce paiement n'est pas le vôtre.");
        }
        return p;
    }

    @Transactional(readOnly = true)
    public Page<Paiement> lister(UUID etudiantId, TypePaiement type, StatutPaiement statut, int page, int taille) {
        return new Page<>(paiements.lister(etudiantId, type, statut, page, taille), page, taille,
                paiements.compter(etudiantId, type, statut));
    }

    /** Export CSV de l'historique (séparateur « ; », UTF-8) ; aucun numéro de téléphone. */
    @Transactional(readOnly = true)
    public String exporter(UUID etudiantId) {
        StringBuilder csv = new StringBuilder("date;type;statut;montant_fcfa;operateur;reference_operateur;quittance\n");
        for (Paiement p : paiements.tous(etudiantId)) {
            csv.append(p.creeLe().atZone(proprietes.fuseau()).toLocalDateTime()).append(';')
                    .append(p.type()).append(';').append(p.statut()).append(';')
                    .append(p.montant().valeur()).append(';').append(p.operateur()).append(';')
                    .append(Optional.ofNullable(p.referenceOperateur()).orElse("")).append(';')
                    .append(Optional.ofNullable(p.quittanceNumero()).orElse("")).append('\n');
        }
        return csv.toString();
    }

    private LocalDate aujourdhui() {
        return LocalDate.now(horloge.withZone(proprietes.fuseau()));
    }
}
