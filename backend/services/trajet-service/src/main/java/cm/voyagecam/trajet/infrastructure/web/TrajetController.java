package cm.voyagecam.trajet.infrastructure.web;

import cm.voyagecam.trajet.application.TrajetApplicationService;
import cm.voyagecam.trajet.domain.model.Depart;
import cm.voyagecam.trajet.infrastructure.web.dto.*;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/departs")
public class TrajetController {
    private final TrajetApplicationService service;

    public TrajetController(TrajetApplicationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Depart> creer(@Valid @RequestBody CreerDepartRequest req) {
        Depart d = service.creerDepart(req.ligneId(), req.villeDepart(), req.villeArrivee(),
                req.dateDepart(), req.classeBus(), req.nombreSieges(), req.prixFcfa());
        return ResponseEntity.created(URI.create("/api/v1/departs/" + d.id())).body(d);
    }

    @GetMapping
    public List<Depart> rechercher(@RequestParam String villeDepart, @RequestParam String villeArrivee) {
        return service.rechercherDeparts(villeDepart, villeArrivee);
    }

    @PostMapping("/{departId}/sieges/{numero}/bloquer")
    public BlocageSiegeResponse bloquer(
            @PathVariable UUID departId,
            @PathVariable int numero,
            @Valid @RequestBody BloquerSiegeRequest req) {
        Instant expireAt = service.bloquerSiege(departId, numero, req.reservationId(), Instant.now());
        return new BlocageSiegeResponse(departId, numero, req.reservationId(), expireAt);
    }

    @PostMapping("/{departId}/sieges/{numero}/confirmer")
    public ResponseEntity<Void> confirmer(@PathVariable UUID departId, @PathVariable int numero) {
        service.confirmerSiege(departId, numero);
        return ResponseEntity.noContent().build();
    }
}
