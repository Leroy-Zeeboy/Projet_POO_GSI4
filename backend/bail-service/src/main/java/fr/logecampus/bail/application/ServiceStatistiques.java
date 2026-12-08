package fr.logecampus.bail.application;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.bail.domaine.bail.EtatBail;
import fr.logecampus.bail.domaine.dossier.EtatDossier;
import fr.logecampus.bail.domaine.port.DepotBaux;
import fr.logecampus.bail.domaine.port.DepotDossiers;
import fr.logecampus.bail.domaine.port.DepotReservations;
import fr.logecampus.bail.domaine.port.DepotVisites;
import fr.logecampus.bail.domaine.reservation.EtatReservation;
import fr.logecampus.bail.domaine.visite.EtatVisite;

/** Indicateurs du tableau de bord (EF-59) : visites, dossiers, réservations et baux par statut. */
@Service
public class ServiceStatistiques {

    private final DepotVisites visites;
    private final DepotDossiers dossiers;
    private final DepotReservations reservations;
    private final DepotBaux baux;

    public ServiceStatistiques(DepotVisites visites, DepotDossiers dossiers, DepotReservations reservations,
            DepotBaux baux) {
        this.visites = visites;
        this.dossiers = dossiers;
        this.reservations = reservations;
        this.baux = baux;
    }

    @Transactional(readOnly = true)
    public Statistiques calculer() {
        return new Statistiques(visites.compterParStatut(), dossiers.compterParStatut(),
                reservations.compterParStatut(), baux.compterParStatut());
    }

    public record Statistiques(Map<EtatVisite, Long> visitesParStatut, Map<EtatDossier, Long> dossiersParStatut,
            Map<EtatReservation, Long> reservationsParStatut, Map<EtatBail, Long> bauxParStatut) {
    }
}
