package fr.logecampus.paiement.application;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.DecompteCaution;
import fr.logecampus.paiement.domaine.NatureDecaissement;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.StatutDecaissement;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository;
import fr.logecampus.paiement.infrastructure.persistance.BailSuiviRepository.BailSuivi;
import fr.logecampus.paiement.infrastructure.persistance.DecaissementRepository;
import fr.logecampus.paiement.infrastructure.persistance.DecompteRepository;
import fr.logecampus.paiement.infrastructure.persistance.DecompteRepository.DecompteEnregistre;
import fr.logecampus.paiement.infrastructure.persistance.GrandLivreRepository;
import fr.logecampus.paiement.infrastructure.persistance.PaiementRepository;

/** Remboursement de la caution de réservation (EF-31) et restitution en fin de bail (EF-42, RG-12). */
@Service
public class ServiceCaution {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceCaution.class);

    /** EF-31 : remboursement si le bailleur refuse ou annule. Les autres motifs restent une question ouverte (RG-06). */
    private static final Set<String> MOTIFS_REMBOURSES = Set.of("REFUS_BAILLEUR", "ANNULATION_BAILLEUR");

    private final PaiementRepository paiements;
    private final BailSuiviRepository baux;
    private final DecompteRepository decomptes;
    private final DecaissementRepository decaissements;
    private final GrandLivreRepository grandLivre;
    private final ServiceDecaissements serviceDecaissements;
    private final PublicateurEvenements publicateur;
    private final ProprietesPaiement proprietes;
    private final Journal journal;
    private final Clock horloge;

    @SuppressWarnings("java:S107")
    public ServiceCaution(PaiementRepository paiements, BailSuiviRepository baux, DecompteRepository decomptes,
            DecaissementRepository decaissements, GrandLivreRepository grandLivre,
            ServiceDecaissements serviceDecaissements, PublicateurEvenements publicateur,
            ProprietesPaiement proprietes, Journal journal, Clock horloge) {
        this.paiements = paiements;
        this.baux = baux;
        this.decomptes = decomptes;
        this.decaissements = decaissements;
        this.grandLivre = grandLivre;
        this.serviceDecaissements = serviceDecaissements;
        this.publicateur = publicateur;
        this.proprietes = proprietes;
        this.journal = journal;
        this.horloge = horloge;
    }

    /** Réception de reservation.annulee. */
    @Transactional
    public void surReservationAnnulee(UUID logementId, UUID etudiantId, String motif, UUID paiementId) {
        if (!MOTIFS_REMBOURSES.contains(motif)) {
            journal.tracer("ANNULATION_SANS_REMBOURSEMENT", Journal.SYSTEME, paiementId, null, "motif " + motif);
            return;
        }
        Optional<Paiement> caution = paiementId != null
                ? paiements.trouver(paiementId)
                : paiements.cautionConfirmee(etudiantId, logementId);
        if (caution.isEmpty() || caution.get().statut() != StatutPaiement.CONFIRME
                || decaissements.remboursementEnCours(caution.get().id())) {
            return;
        }
        Paiement p = caution.get();
        verser(NatureDecaissement.REMBOURSEMENT_CAUTION, p, p.montant(), null, "remboursement:" + p.id());
    }

    /** Réception de bail.termine : décompte RG-12, notifié, puis versement de la part restituée. */
    @Transactional
    public void surBailTermine(UUID bailId, MontantFcfa degradations, LocalDate dateSortie) {
        BailSuivi bail = baux.trouverPourMiseAJour(bailId)
                .orElseThrow(() -> new IllegalStateException("bail.termine reçu avant bail.signe pour " + bailId));
        Optional<Paiement> caution = paiements.cautionConfirmee(bail.etudiantId(), bail.logementId());
        MontantFcfa encaissee = caution.map(Paiement::montant).orElse(MontantFcfa.ZERO);
        DecompteCaution decompte = DecompteCaution.calculer(encaissee, degradations,
                DecompteCaution.loyersImpayes(baux.echeances(bailId), dateSortie));
        if (!decomptes.enregistrer(bailId, decompte, dateSortie, dateSortie.plusDays(proprietes.delaiRestitutionJours()))) {
            return;
        }
        baux.terminer(bailId);
        publicateur.publier(Topics.CAUTION_RESTITUEE, bailId.toString(), Map.of(
                "bailId", bailId.toString(),
                "etudiantId", bail.etudiantId().toString(),
                "bailleurId", bail.bailleurId().toString(),
                "cautionFcfa", decompte.caution().valeur(),
                "degradationsFcfa", decompte.degradations().valeur(),
                "loyersImpayesFcfa", decompte.loyersImpayes().valeur(),
                "montantRestitueFcfa", decompte.montantRestitue().valeur()));
        journal.tracer("DECOMPTE_CAUTION", Journal.SYSTEME, bailId, decompte.montantRestitue(),
                "caution " + encaissee.valeur() + " ; degradations " + degradations.valeur()
                        + " ; impayes " + decompte.loyersImpayes().valeur());
        if (decompte.montantRestitue().equals(MontantFcfa.ZERO) || caution.isEmpty()) {
            decomptes.marquerVerse(bailId);
            return;
        }
        verser(NatureDecaissement.RESTITUTION_CAUTION, caution.get(), decompte.montantRestitue(), bailId,
                "restitution:" + bailId);
    }

    /** Versement à l'étudiant, sur le numéro qui a payé la caution, débité du solde virtuel du bailleur. */
    private void verser(NatureDecaissement nature, Paiement caution, MontantFcfa montant, UUID bailId, String graine) {
        decaissements.verrouillerDecaissements();
        if (montant.depasse(grandLivre.soldeBailleur(caution.bailleurId()))
                || montant.depasse(serviceDecaissements.liquiditesDisponibles())) {
            // Question ouverte : le bailleur a déjà retiré l'argent ; régularisation manuelle par l'administrateur.
            LOG.error("{} de {} bloqué : solde du bailleur ou liquidités insuffisants", nature, caution.id());
            journal.tracer(nature + "_BLOQUE", Journal.SYSTEME, caution.id(), montant, "fonds insuffisants");
            return;
        }
        UUID cle = UUID.nameUUIDFromBytes(graine.getBytes(StandardCharsets.UTF_8));
        Decaissement d = new Decaissement(UUID.randomUUID(), nature, StatutDecaissement.EN_ATTENTE,
                caution.etudiantId(), caution.bailleurId(), caution.logementId(), bailId, caution.id(), montant,
                caution.operateur(), caution.numeroPayeur(), null, null, cle, Instant.now(horloge), null);
        serviceDecaissements.lancer(d, Journal.SYSTEME);
    }

    @Transactional(readOnly = true)
    public DecompteEnregistre decompte(UUID bailId, UUID utilisateurId) {
        BailSuivi bail = baux.trouver(bailId).orElseThrow(() -> new IntrouvableException("Bail inconnu."));
        if (!bail.etudiantId().equals(utilisateurId) && !bail.bailleurId().equals(utilisateurId)) {
            throw new AccesInterditException("Ce bail n'est pas le vôtre.");
        }
        return decomptes.lire(bailId).orElseThrow(() -> new IntrouvableException("Le bail n'est pas encore terminé."));
    }
}
