package fr.logecampus.logement.application;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.port.DepotAnnonces;
import fr.logecampus.logement.domaine.port.DepotModeration;

/** Statut de l'annonce suivant les événements de bail-service (chambre.reservee, bail.signe, bail.termine…). */
@Service
public class ServiceOccupation {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceOccupation.class);

    private final DepotAnnonces annonces;
    private final DepotModeration moderation;
    private final ServiceAnnonces serviceAnnonces;

    public ServiceOccupation(DepotAnnonces annonces, DepotModeration moderation, ServiceAnnonces serviceAnnonces) {
        this.annonces = annonces;
        this.moderation = moderation;
        this.serviceAnnonces = serviceAnnonces;
    }

    @Transactional
    public void reserver(UUID logementId) {
        annonces.trouver(logementId).ifPresentOrElse(annonce -> {
            annonce.reserver();
            enregistrer(annonce);
        }, () -> LOG.warn("chambre.reservee pour un logement inconnu : {}", logementId));
    }

    @Transactional
    public void louer(UUID bailId, UUID logementId, UUID etudiantId, UUID bailleurId) {
        moderation.memoriserBail(bailId, logementId, etudiantId, bailleurId);
        annonces.trouver(logementId).ifPresent(annonce -> {
            annonce.louer();
            enregistrer(annonce);
        });
    }

    /** Réservation annulée ou expirée : la chambre redevient disponible si elle était réservée. */
    @Transactional
    public void annulerReservation(UUID logementId) {
        annonces.trouver(logementId).filter(a -> a.etat() == EtatAnnonce.RESERVEE).ifPresent(annonce -> {
            annonce.liberer();
            enregistrer(annonce);
        });
    }

    @Transactional
    public void terminerBail(UUID bailId) {
        moderation.logementDuBail(bailId).flatMap(annonces::trouver)
                .filter(a -> a.etat() == EtatAnnonce.LOUEE)
                .ifPresent(annonce -> {
                    annonce.liberer();
                    enregistrer(annonce);
                });
    }

    private void enregistrer(Annonce annonce) {
        annonces.mettreAJour(annonce);
        serviceAnnonces.publierStatut(annonce);
    }
}
