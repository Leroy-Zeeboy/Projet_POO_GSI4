package cm.voyagecam.embarquement.infrastructure.web;

import cm.voyagecam.embarquement.application.EmbarquementApplicationService;
import cm.voyagecam.embarquement.domain.model.*;
import cm.voyagecam.embarquement.infrastructure.web.dto.ScanEmbarquementRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class EmbarquementController {
    private final EmbarquementApplicationService service;

    public EmbarquementController(EmbarquementApplicationService service) { this.service = service; }

    @GetMapping("/embarquements/departs/{departId}/billets-valides")
    public List<BilletAutorise> billetsHorsLigne(@PathVariable UUID departId) {
        return service.listerBilletsHorsLigne(departId);
    }

    @PostMapping("/embarquements/scans")
    public EmbarquementPassager scanner(@Valid @RequestBody ScanEmbarquementRequest req) {
        return service.embarquerParQr(req.departId(), req.qrCode(), req.numeroCni(), req.contactUrgence(), req.scanneAt());
    }

    @PostMapping("/embarquements/sync")
    public List<EmbarquementPassager> synchroniserLot(@Valid @RequestBody List<ScanEmbarquementRequest> lot) {
        return lot.stream()
                .map(r -> service.embarquerParQr(r.departId(), r.qrCode(), r.numeroCni(), r.contactUrgence(), r.scanneAt()))
                .toList();
    }

    @PostMapping("/manifestes/{departId}/cloturer")
    public Manifeste cloturer(@PathVariable UUID departId) {
        return service.cloturerManifeste(departId);
    }

    @GetMapping("/manifestes/{departId}")
    public Manifeste consulter(@PathVariable UUID departId) {
        return service.consulterManifeste(departId);
    }
}
