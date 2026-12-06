package com.example.etatCivilPlus.referentiel.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.referentiel.dto.ReferentielDTO;
import com.example.etatCivilPlus.referentiel.dto.ReferentielRequest;
import com.example.etatCivilPlus.referentiel.application.port.in.ReferentielService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/referentiels")
public class ReferentielController {
    private final ReferentielService referentielService;

    public ReferentielController(ReferentielService referentielService) {
        this.referentielService = referentielService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("referentiel-service - Gestion des référentiels");
    }

    @GetMapping
    public ResponseEntity<List<ReferentielDTO>> findAll() {
        return ResponseEntity.ok(referentielService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReferentielDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(referentielService.findById(id));
    }

    @GetMapping("/categorie/{categorie}")
    public ResponseEntity<List<ReferentielDTO>> findByCategorie(@PathVariable String categorie) {
        return ResponseEntity.ok(referentielService.findByCategorie(categorie));
    }

    @GetMapping("/actif")
    public ResponseEntity<List<ReferentielDTO>> findByActif(@RequestParam(defaultValue = "true") boolean actif) {
        return ResponseEntity.ok(referentielService.findByActif(actif));
    }

    @PostMapping
    public ResponseEntity<ReferentielDTO> create(@Valid @RequestBody ReferentielRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(referentielService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReferentielDTO> update(@PathVariable Long id,
                                                  @Valid @RequestBody ReferentielRequest request) {
        return ResponseEntity.ok(referentielService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        referentielService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
