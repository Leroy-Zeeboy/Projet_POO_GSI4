package com.example.etatCivilPlus.referentiel.controller;

import com.example.etatCivilPlus.referentiel.dto.ReferentielDTO;
import com.example.etatCivilPlus.referentiel.dto.ReferentielRequest;
import com.example.etatCivilPlus.referentiel.model.Referentiel;
import com.example.etatCivilPlus.referentiel.repository.ReferentielRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/referentiels")
public class ReferentielController {

    private final ReferentielRepository referentielRepository;

    public ReferentielController(ReferentielRepository referentielRepository) {
        this.referentielRepository = referentielRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("referentiel-service - Gestion des référentiels");
    }

    @GetMapping
    public ResponseEntity<List<ReferentielDTO>> findAll() {
        List<ReferentielDTO> referentiels = referentielRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(referentiels);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReferentielDTO> findById(@PathVariable Long id) {
        return referentielRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/categorie/{categorie}")
    public ResponseEntity<List<ReferentielDTO>> findByCategorie(@PathVariable String categorie) {
        List<ReferentielDTO> referentiels = referentielRepository.findByCategorie(categorie).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(referentiels);
    }

    @GetMapping("/actif")
    public ResponseEntity<List<ReferentielDTO>> findByActif(@RequestParam(defaultValue = "true") boolean actif) {
        List<ReferentielDTO> referentiels = referentielRepository.findByActif(actif).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(referentiels);
    }

    @PostMapping
    public ResponseEntity<ReferentielDTO> create(@Valid @RequestBody ReferentielRequest request) {
        if (referentielRepository.existsByCode(request.getCode())) {
            return ResponseEntity.badRequest().build();
        }
        Referentiel referentiel = new Referentiel(
                request.getCode(),
                request.getLibelle(),
                request.getCategorie(),
                request.getDescription(),
                request.getActif() != null ? request.getActif() : true
        );
        Referentiel saved = referentielRepository.save(referentiel);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReferentielDTO> update(@PathVariable Long id, @Valid @RequestBody ReferentielRequest request) {
        return referentielRepository.findById(id)
                .map(referentiel -> {
                    referentiel.setCode(request.getCode());
                    referentiel.setLibelle(request.getLibelle());
                    referentiel.setCategorie(request.getCategorie());
                    referentiel.setDescription(request.getDescription());
                    referentiel.setActif(request.getActif());
                    Referentiel updated = referentielRepository.save(referentiel);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (referentielRepository.existsById(id)) {
            referentielRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private ReferentielDTO toDTO(Referentiel referentiel) {
        return new ReferentielDTO(
                referentiel.getId(),
                referentiel.getCode(),
                referentiel.getLibelle(),
                referentiel.getCategorie(),
                referentiel.getDescription(),
                referentiel.getActif(),
                referentiel.getCreatedAt(),
                referentiel.getUpdatedAt()
        );
    }
}