package com.example.etatCivilPlus.acte.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.acte.dto.*;
import com.example.etatCivilPlus.acte.application.port.in.ActeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/actes")
public class ActeController {

    private final ActeService acteService;

    public ActeController(ActeService acteService) {
        this.acteService = acteService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("acte-service - Gestion des actes d'état civil");
    }

    @GetMapping
    public ResponseEntity<List<ActeDTO>> findAll() {
        return ResponseEntity.ok(acteService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActeDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(acteService.findById(id));
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<ActeDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        return ResponseEntity.ok(acteService.findByCitoyenId(citoyenId));
    }

    @PostMapping
    public ResponseEntity<ActeDTO> create(@Valid @RequestBody ActeRequest request) {
        ActeDTO created = acteService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActeDTO> update(@PathVariable Long id, @Valid @RequestBody ActeRequest request) {
        return ResponseEntity.ok(acteService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        acteService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/signature")
    public ResponseEntity<ActeDTO> signer(@PathVariable Long id,
                                         @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(acteService.signer(id, body));
    }

    @PostMapping("/{id}/revocation")
    public ResponseEntity<ActeDTO> revoquer(@PathVariable Long id) {
        return ResponseEntity.ok(acteService.revoquer(id));
    }

    @PostMapping("/{id}/mentions")
    public ResponseEntity<Map<String, Object>> ajouterMention(
            @PathVariable Long id, @Valid @RequestBody MentionRequest request) {
        return ResponseEntity.ok(acteService.ajouterMention(id, request));
    }
}
