package fr.logecampus.bail.application;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.commun.AccesRefuseException;
import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.DepotBaux;
import fr.logecampus.bail.domaine.port.DepotReservations;
import fr.logecampus.bail.domaine.port.PublicationEvenements;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.bail.domaine.reservation.Reservation;
import fr.logecampus.commun.evenement.Topics;

/**
 * Réservation par caution (EF-30, EF-31 ; RG-05 à RG-08). Confirmée uniquement sur paiement.confirme ;
 * un paiement en échec ne réserve rien. Expiration paramétrable (RG-06, proposition 48 h).
 */
@Service
public class ServiceReservations {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceReservations.class);

    private final DepotReservations depot;
    private final DepotBaux baux;
    private final CatalogueLogements catalogue;
    private final PublicationEvenements evenements;
    private final Horloge horloge;
    private final Duration delaiExpiration;

    public ServiceReservations(DepotReservations depot, DepotBaux baux, CatalogueLogements catalogue,
            PublicationEvenements evenements, Horloge horloge,
            @Value("${logecampus.reservation.expiration-active:true}") boolean expirationActive,
            @Value("${logecampus.reservation.delai-expiration:PT48H}") Duration delaiExpiration) {
        this.depot = depot;
        this.baux = baux;
        this.catalogue = catalogue;
        this.evenements = evenements;
        this.horloge = horloge;
        this.delaiExpiration = expirationActive ? delaiExpiration : null;
    }

    /** E03 → E04 : la caution vient du logement ; le client lance ensuite le paiement CAUTION. */
    @Transactional
    public Reservation ouvrir(UUID etudiantId, UUID logementId) {
        Optional<Reservation> existante = depot.enAttente(logementId, etudiantId);
        if (existante.isPresent()) {
            return existante.get();
        }
        CatalogueLogements.ConditionsLogement logement = catalogue.conditions(logementId);
        if (logement.caution() == null) {
            throw new ConflitException("Ce logement n'a pas de caution configurée : réservation en ligne impossible (RG-05).");
        }
        if (!logement.publiee() || depot.confirmeeDuLogement(logementId).isPresent()
                || baux.enCoursSurLogement(logementId)) {
            throw new ConflitException("Ce logement est déjà réservé ou loué (RG-07).");
        }
        Reservation reservation = Reservation.ouvrir(UUID.randomUUID(), logementId, logement.bailleurId(), etudiantId,
                logement.titre(), logement.caution(), horloge.maintenant());
        depot.creer(reservation);
        return reservation;
    }

    @Transactional(readOnly = true)
    public List<Reservation> mesReservations(UUID etudiantId) {
        return depot.deLEtudiant(etudiantId);
    }

    /** L'étudiant ou le bailleur annule ; la caution est remboursée par paiement-service (EF-31). */
    @Transactional
    public Reservation annuler(UUID reservationId, UUID utilisateur) {
        Reservation reservation = depot.trouver(reservationId)
                .orElseThrow(() -> new RessourceIntrouvableException("Réservation introuvable."));
        MotifAnnulation motif;
        if (reservation.etudiantId().equals(utilisateur)) {
            motif = MotifAnnulation.ANNULATION_ETUDIANT;
        } else if (utilisateur.equals(reservation.bailleurId())) {
            motif = MotifAnnulation.ANNULATION_BAILLEUR;
        } else {
            throw new AccesRefuseException("Cette réservation ne vous concerne pas.");
        }
        annulerEtPublier(reservation, motif);
        return reservation;
    }

    /** Refus du dossier : la réservation de l'étudiant sur ce logement est annulée. */
    @Transactional
    public void annulerReservationDe(UUID logementId, UUID etudiantId, MotifAnnulation motif) {
        depot.confirmeeDuLogement(logementId).filter(r -> r.etudiantId().equals(etudiantId))
                .or(() -> depot.enAttente(logementId, etudiantId))
                .ifPresent(r -> annulerEtPublier(r, motif));
    }

    /**
     * paiement.confirme de type CAUTION (RG-09) : confirme la réservation en attente, ou rattache la caution
     * au bail signé (RG-08). Idempotence assurée par l'eventId en amont.
     */
    @Transactional
    public void cautionPayee(UUID paiementId, UUID logementId, UUID etudiantId, UUID bailId) {
        Optional<Bail> bail = bailId != null ? baux.trouver(bailId) : baux.signeSansCaution(logementId, etudiantId);
        if (bail.isPresent()) {
            bail.get().enregistrerCautionPayee(horloge.maintenant());
            baux.mettreAJour(bail.get());
            return;
        }
        Optional<Reservation> enAttente = depot.enAttente(logementId, etudiantId);
        if (enAttente.isEmpty()) {
            LOG.warn("Caution {} confirmée sans réservation en attente pour le logement {}", paiementId, logementId);
            return;
        }
        Reservation reservation = enAttente.get();
        reservation.confirmer(paiementId, horloge.maintenant(), delaiExpiration);
        if (depot.confirmeeDuLogement(logementId).isPresent() || baux.enCoursSurLogement(logementId)) {
            // RG-07 : un autre étudiant a été confirmé entre-temps ; la caution est remboursée.
            annulerEtPublier(reservation, MotifAnnulation.ANNULATION_BAILLEUR);
            return;
        }
        depot.mettreAJour(reservation);
        evenements.publier(Topics.CHAMBRE_RESERVEE, reservation.id().toString(),
                new Evenements.ChambreReservee(reservation.id(), logementId, etudiantId));
    }

    /** RG-06 : réservations confirmées sans bail signé à l'échéance. Renvoie le nombre d'expirations. */
    @Transactional
    public int expirerEchues() {
        int nombre = 0;
        for (Reservation reservation : depot.echues(horloge.maintenant())) {
            if (reservation.expirerSiEchue(horloge.maintenant())) {
                depot.mettreAJour(reservation);
                publierAnnulation(reservation);
                nombre++;
            }
        }
        return nombre;
    }

    /** Bail signé : la caution de la réservation accompagne le bail (RG-08). */
    @Transactional
    public boolean convertirEnBail(UUID logementId, UUID etudiantId) {
        Optional<Reservation> confirmee = depot.confirmeeDuLogement(logementId)
                .filter(r -> r.etudiantId().equals(etudiantId));
        confirmee.ifPresent(r -> {
            r.convertirEnBail();
            depot.mettreAJour(r);
        });
        return confirmee.isPresent();
    }

    /** RG-07 : un autre étudiant a-t-il une réservation confirmée sur ce logement ? */
    @Transactional(readOnly = true)
    public boolean reserveParUnAutre(UUID logementId, UUID etudiantId) {
        return depot.confirmeeDuLogement(logementId).filter(r -> !r.etudiantId().equals(etudiantId)).isPresent();
    }

    private void annulerEtPublier(Reservation reservation, MotifAnnulation motif) {
        reservation.annuler(motif);
        depot.mettreAJour(reservation);
        publierAnnulation(reservation);
    }

    private void publierAnnulation(Reservation r) {
        evenements.publier(Topics.RESERVATION_ANNULEE, r.id().toString(), new Evenements.ReservationAnnulee(r.id(),
                r.logementId(), r.etudiantId(), r.motifAnnulation(), r.paiementId()));
    }
}
