package fr.logecampus.bail.api;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.bail.application.ServiceReservations;
import jakarta.validation.Valid;

/** E04, E05 : réservation par caution (EF-30, EF-31 ; RG-05 à RG-07). */
@RestController
@RequestMapping("/api/reservations")
class ControleurReservations {

    private final ServiceReservations reservations;

    ControleurReservations(ServiceReservations reservations) {
        this.reservations = reservations;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    Dtos.Reservation ouvrir(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Dtos.DemandeReservation demande) {
        return Mappeur.reservation(reservations.ouvrir(UtilisateurConnecte.id(jwt), demande.logementId()));
    }

    @GetMapping("/miennes")
    @PreAuthorize("hasRole('ETUDIANT_INSCRIT')")
    List<Dtos.Reservation> miennes(@AuthenticationPrincipal Jwt jwt) {
        return reservations.mesReservations(UtilisateurConnecte.id(jwt)).stream().map(Mappeur::reservation).toList();
    }

    /** EF-31 : annulation par l'étudiant ou le bailleur ; publie reservation.annulee (remboursement de la caution). */
    @PostMapping("/{reservationId}/annulation")
    @PreAuthorize("hasAnyRole('ETUDIANT_INSCRIT', 'BAILLEUR')")
    Dtos.Reservation annuler(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID reservationId) {
        return Mappeur.reservation(reservations.annuler(reservationId, UtilisateurConnecte.id(jwt)));
    }
}
