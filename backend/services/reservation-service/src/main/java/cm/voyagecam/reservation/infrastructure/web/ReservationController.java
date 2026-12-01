package cm.voyagecam.reservation.infrastructure.web;

import cm.voyagecam.reservation.application.ReservationApplicationService;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.infrastructure.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ReservationController {
    private final ReservationApplicationService service;

    public ReservationController(ReservationApplicationService service) { this.service = service; }

    @PostMapping("/reservations")
    public ResponseEntity<Reservation> creer(@Valid @RequestBody CreerReservationRequest req) {
        Reservation r = service.creerReservation(req.departId(), req.siegeNumero(),
                req.passagerId(), req.nomPassager(), req.montantFcfa());
        return ResponseEntity.created(URI.create("/api/v1/reservations/" + r.id())).body(r);
    }

    @GetMapping("/reservations/{id}")
    public Reservation obtenir(@PathVariable UUID id) {
        return service.trouverReservation(id);
    }

    @PostMapping("/reservations/{id}/confirmer")
    public Billet confirmer(@PathVariable UUID id, @Valid @RequestBody ConfirmerReservationRequest req) {
        return service.confirmerApresPaiement(id, req.dateDepart());
    }

    @PostMapping("/billets/{id}/annuler")
    public Billet annuler(@PathVariable UUID id) {
        return service.annulerBillet(id, Instant.now());
    }

    @PostMapping("/billets/{id}/reporter")
    public Billet reporter(@PathVariable UUID id) {
        return service.reporterBillet(id, Instant.now());
    }
}
