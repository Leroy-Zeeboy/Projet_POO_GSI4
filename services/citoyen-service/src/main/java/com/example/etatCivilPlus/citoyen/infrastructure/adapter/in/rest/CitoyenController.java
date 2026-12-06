package com.example.etatCivilPlus.citoyen.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.citoyen.dto.CitoyenDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenEtatCivilProjectionDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenRequest;
import com.example.etatCivilPlus.citoyen.application.port.in.CitoyenService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/citoyens")
public class CitoyenController {

    private final CitoyenService citoyenService;

    public CitoyenController(CitoyenService citoyenService) {
        this.citoyenService = citoyenService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("citoyen-service - Gestion des citoyens");
    }

    @GetMapping
    public ResponseEntity<List<CitoyenDTO>> findAll() {
        return ResponseEntity.ok(citoyenService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitoyenDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(citoyenService.findById(id));
    }

    @GetMapping("/{id}/evenements-etat-civil")
    public ResponseEntity<List<CitoyenEtatCivilProjectionDTO>> evenementsEtatCivil(@PathVariable Long id) {
        return ResponseEntity.ok(citoyenService.evenementsEtatCivil(id));
    }

    @GetMapping("/search")
    public ResponseEntity<List<CitoyenDTO>> searchByNom(@RequestParam String nom) {
        return ResponseEntity.ok(citoyenService.searchByNom(nom));
    }

    @PostMapping
    public ResponseEntity<CitoyenDTO> create(@Valid @RequestBody CitoyenRequest request) {
        CitoyenDTO created = citoyenService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitoyenDTO> update(@PathVariable Long id, @Valid @RequestBody CitoyenRequest request) {
        return ResponseEntity.ok(citoyenService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        citoyenService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/doublons")
    public ResponseEntity<List<CitoyenDTO>> rechercherDoublons(
            @RequestParam String nom,
            @RequestParam(required = false) LocalDate dateNaissance,
            @RequestParam(required = false) String lieuNaissance) {
        return ResponseEntity.ok(citoyenService.rechercherDoublons(nom, dateNaissance, lieuNaissance));
    }
}
