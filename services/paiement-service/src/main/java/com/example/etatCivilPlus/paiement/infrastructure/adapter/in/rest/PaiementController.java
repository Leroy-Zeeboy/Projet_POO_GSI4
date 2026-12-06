package com.example.etatCivilPlus.paiement.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.paiement.dto.DemandeCopieDTO;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieRequest;
import com.example.etatCivilPlus.paiement.application.port.in.PaiementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {
    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping("/info")
    public String info() {
        return "paiement-service";
    }

    @GetMapping("/demandes")
    public List<DemandeCopieDTO> demandes() {
        return paiementService.demandes();
    }

    @GetMapping("/demandes/citoyen/{citoyenId}")
    public List<DemandeCopieDTO> demandesCitoyen(@PathVariable String citoyenId) {
        return paiementService.demandesCitoyen(citoyenId);
    }

    @PostMapping("/demandes")
    public ResponseEntity<DemandeCopieDTO> creer(@Valid @RequestBody DemandeCopieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paiementService.creer(request));
    }

    @PostMapping("/callbacks/{callbackId}")
    public ResponseEntity<DemandeCopieDTO> callback(@PathVariable String callbackId,
                                                     @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(paiementService.callback(callbackId, body));
    }
}
