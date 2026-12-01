package cm.voyagecam.reservation.infrastructure.web;

import cm.voyagecam.reservation.application.ReservationApplicationService;
import cm.voyagecam.reservation.domain.model.*;
import cm.voyagecam.reservation.infrastructure.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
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
                req.passagerNom(), req.passagerTelephone(), req.montantFcfa(), req.dateDepart());
        return ResponseEntity.created(URI.create("/api/v1/reservations/" + r.id())).body(r);
    }

    @PostMapping("/reservations/{id}/confirmer")
    public Billet confirmer(@PathVariable UUID id) {
        return service.confirmerApresPaiement(id);
    }

    @GetMapping("/billets/{id}")
    public Billet obtenirBillet(@PathVariable UUID id) {
        return service.obtenirBillet(id);
    }

    @GetMapping(value = "/billets/{id}/qr", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] obtenirQr(@PathVariable UUID id) {
        return service.obtenirQrPng(id);
    }

    @PostMapping("/billets/{id}/annuler")
    public AnnulationResponse annuler(@PathVariable UUID id) {
        Billet.ResultatAnnulation res = service.annulerBillet(id, Instant.now());
        return new AnnulationResponse(res.billetAnnule().id(), res.billetAnnule().statut(), res.montantRembourse());
    }

    @PostMapping("/billets/{id}/reporter")
    public Billet reporter(@PathVariable UUID id, @Valid @RequestBody ReporterBilletRequest req) {
        return service.reporterBillet(id, req.nouveauDepartId(), req.nouveauSiege(), req.nouvelleDateDepart(), Instant.now());
    }
}
