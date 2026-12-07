package fr.logecampus.bail.application;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.dossier.DecisionDossier;
import fr.logecampus.bail.domaine.dossier.Dossier;
import fr.logecampus.bail.domaine.dossier.EtatDossier;
import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.DepotDossiers;
import fr.logecampus.bail.domaine.port.PublicationEvenements;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.commun.evenement.Topics;

/** Dossiers de location (EF-28, EF-29) ; un refus annule la réservation de l'étudiant (EF-31, RG-06). */
@Service
public class ServiceDossiers {

    private final DepotDossiers depot;
    private final CatalogueLogements catalogue;
    private final ServiceReservations reservations;
    private final PublicationEvenements evenements;
    private final Horloge horloge;

    public ServiceDossiers(DepotDossiers depot, CatalogueLogements catalogue, ServiceReservations reservations,
            PublicationEvenements evenements, Horloge horloge) {
        this.depot = depot;
        this.catalogue = catalogue;
        this.reservations = reservations;
        this.evenements = evenements;
        this.horloge = horloge;
    }

    @Transactional
    public Dossier deposer(UUID etudiantId, String nomEtudiant, UUID logementId, String contact, LocalDate dateEntree,
            String message) {
        CatalogueLogements.ConditionsLogement logement = catalogue.conditions(logementId);
        if ("ARCHIVEE".equals(logement.statut()) || "SUSPENDUE".equals(logement.statut())) {
            throw new ConflitException("Ce logement n'accepte plus de dossier.");
        }
        Dossier dossier = Dossier.deposer(UUID.randomUUID(), logementId, logement.bailleurId(), etudiantId, nomEtudiant,
                logement.titre(), contact, dateEntree, message, horloge.maintenant());
        depot.creer(dossier);
        evenements.publier(Topics.DOSSIER_DEPOSE, dossier.id().toString(),
                new Evenements.DossierDepose(dossier.id(), logementId, etudiantId, logement.bailleurId()));
        return dossier;
    }

    @Transactional(readOnly = true)
    public List<Dossier> mesDossiers(UUID etudiantId) {
        return depot.deLEtudiant(etudiantId);
    }

    @Transactional(readOnly = true)
    public List<Dossier> recus(UUID bailleurId, EtatDossier statut) {
        return depot.duBailleur(bailleurId, statut);
    }

    @Transactional
    public Dossier decider(UUID dossierId, UUID bailleurId, DecisionDossier decision, String motif) {
        Dossier dossier = trouver(dossierId);
        dossier.decider(bailleurId, decision, motif, horloge.maintenant());
        depot.mettreAJour(dossier);
        if (decision != DecisionDossier.DEMANDER_PIECES) {
            evenements.publier(Topics.DOSSIER_DECIDE, dossierId.toString(),
                    new Evenements.DossierDecide(dossierId, dossier.etat().name(), dossier.logementId(),
                            dossier.etudiantId(), dossier.bailleurId()));
        }
        if (decision == DecisionDossier.REFUSER) {
            reservations.annulerReservationDe(dossier.logementId(), dossier.etudiantId(), MotifAnnulation.REFUS_BAILLEUR);
        }
        return dossier;
    }

    @Transactional(readOnly = true)
    public Dossier trouver(UUID dossierId) {
        return depot.trouver(dossierId).orElseThrow(() -> new RessourceIntrouvableException("Dossier introuvable."));
    }

    void marquerBailPrepare(Dossier dossier, UUID bailleurId) {
        dossier.preparerBail(bailleurId);
        depot.mettreAJour(dossier);
    }
}
