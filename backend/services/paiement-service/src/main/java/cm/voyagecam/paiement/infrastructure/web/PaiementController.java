package cm.voyagecam.paiement.infrastructure.web;

import cm.voyagecam.paiement.application.PaiementApplicationService;
import cm.voyagecam.paiement.domain.model.Paiement;
import cm.voyagecam.paiement.infrastructure.web.dto.CreerPaiementRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/paiements")
public class PaiementController {
    private final PaiementApplicationService service;

    public PaiementController(PaiementApplicationService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<Paiement> payer(
            @RequestHeader("Idempotency-Key") String idempotencyKey,
            @Valid @RequestBody CreerPaiementRequest req) {
        Paiement p = service.effectuerPaiement(req.reservationId(), req.montantFcfa(), req.mode(),
                req.telephone(), idempotencyKey, req.dateDepart());
        return ResponseEntity.created(URI.create("/api/v1/paiements/" + p.id())).body(p);
    }

    @GetMapping("/{id}")
    public Paiement obtenir(@PathVariable UUID id) {
        return service.trouverParId(id);
    }

    @PostMapping("/{id}/rembourser")
    public Paiement rembourser(@PathVariable UUID id) {
        return service.rembourser(id);
    }
}
