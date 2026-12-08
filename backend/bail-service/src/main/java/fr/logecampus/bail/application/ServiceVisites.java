package fr.logecampus.bail.application;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.DepotVisites;
import fr.logecampus.bail.domaine.port.PublicationEvenements;
import fr.logecampus.bail.domaine.visite.Creneau;
import fr.logecampus.bail.domaine.visite.DecisionVisite;
import fr.logecampus.bail.domaine.visite.EtatVisite;
import fr.logecampus.bail.domaine.visite.Visite;
import fr.logecampus.commun.evenement.Topics;

/** Visites gratuites (EF-25, EF-26, RG-04) : aucun paiement n'est demandé. */
@Service
public class ServiceVisites {

    private final DepotVisites depot;
    private final CatalogueLogements catalogue;
    private final PublicationEvenements evenements;
    private final Horloge horloge;

    public ServiceVisites(DepotVisites depot, CatalogueLogements catalogue, PublicationEvenements evenements,
            Horloge horloge) {
        this.depot = depot;
        this.catalogue = catalogue;
        this.evenements = evenements;
        this.horloge = horloge;
    }

    @Transactional
    public Visite demander(UUID etudiantId, UUID logementId, LocalDate date, Creneau creneau) {
        CatalogueLogements.ConditionsLogement logement = catalogue.conditions(logementId);
        if (!logement.publiee() || !logement.visiteDisponible()) {
            throw new ConflitException("Ce logement ne propose pas de visite pour le moment.");
        }
        Visite visite = Visite.demander(UUID.randomUUID(), logementId, logement.bailleurId(), etudiantId,
                logement.titre(), date, creneau, horloge.aujourdhui(), horloge.maintenant());
        depot.creer(visite);
        evenements.publier(Topics.VISITE_DEMANDEE, visite.id().toString(), new Evenements.VisiteDemandee(visite.id(),
                logementId, date, creneau.codeEvenement(), etudiantId, logement.bailleurId()));
        return visite;
    }

    @Transactional(readOnly = true)
    public List<Visite> mesVisites(UUID etudiantId) {
        return depot.deLEtudiant(etudiantId);
    }

    @Transactional(readOnly = true)
    public List<Visite> recues(UUID bailleurId, EtatVisite statut) {
        return depot.duBailleur(bailleurId, statut);
    }

    @Transactional
    public Visite decider(UUID visiteId, UUID bailleurId, DecisionVisite decision, LocalDate nouvelleDate,
            Creneau nouveauCreneau) {
        Visite visite = depot.trouver(visiteId).orElseThrow(() -> new RessourceIntrouvableException("Visite introuvable."));
        visite.decider(bailleurId, decision, nouvelleDate, nouveauCreneau, horloge.aujourdhui(), horloge.maintenant());
        depot.mettreAJour(visite);
        evenements.publier(Topics.VISITE_DECIDEE, visiteId.toString(),
                new Evenements.VisiteDecidee(visiteId, visite.etat().name(), visite.logementId(), visite.etudiantId(),
                        visite.bailleurId()));
        return visite;
    }

    /** EF-32 : logement-service vérifie qu'une visite confirmée a eu lieu avant un signalement. */
    @Transactional(readOnly = true)
    public boolean aVisite(UUID etudiantId, UUID logementId) {
        return depot.deLEtudiantPourLogement(etudiantId, logementId).stream()
                .anyMatch(v -> v.estEffectuee(horloge.aujourdhui()));
    }
}
