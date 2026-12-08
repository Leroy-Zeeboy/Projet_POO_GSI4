package fr.logecampus.bail.domaine.port;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.bail.domaine.reservation.EtatReservation;
import fr.logecampus.bail.domaine.reservation.Reservation;

/** Persistance des réservations (EF-30, RG-07 garanti aussi par un index unique). */
public interface DepotReservations {

    Optional<Reservation> trouver(UUID id);

    void creer(Reservation reservation);

    void mettreAJour(Reservation reservation);

    List<Reservation> deLEtudiant(UUID etudiantId);

    Optional<Reservation> enAttente(UUID logementId, UUID etudiantId);

    Optional<Reservation> confirmeeDuLogement(UUID logementId);

    /** Réservations confirmées dont l'échéance est atteinte (RG-06). */
    List<Reservation> echues(Instant maintenant);

    Map<EtatReservation, Long> compterParStatut();
}
