package com.example.etatCivilPlus.acte.controller;

import com.example.etatCivilPlus.acte.dto.ActeDTO;
import com.example.etatCivilPlus.acte.dto.ActeRequest;
import com.example.etatCivilPlus.acte.model.*;
import com.example.etatCivilPlus.acte.repository.ActeRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/actes")
public class ActeController {

    private final ActeRepository acteRepository;

    public ActeController(ActeRepository acteRepository) {
        this.acteRepository = acteRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("acte-service - Gestion des actes d'état civil");
    }

    @GetMapping
    public ResponseEntity<List<ActeDTO>> findAll() {
        List<ActeDTO> actes = acteRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(actes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActeDTO> findById(@PathVariable Long id) {
        return acteRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<ActeDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        List<ActeDTO> actes = acteRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(actes);
    }

    @PostMapping
    public ResponseEntity<ActeDTO> create(@Valid @RequestBody ActeRequest request) {
        if (acteRepository.existsByNumero(request.getNumero())) {
            return ResponseEntity.badRequest().build();
        }
        Acte acte = new Acte(
                request.getType(),
                request.getNumero(),
                request.getDate(),
                request.getCitoyenId(),
                request.getContenu()
        );
        Acte saved = acteRepository.save(acte);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActeDTO> update(@PathVariable Long id, @Valid @RequestBody ActeRequest request) {
        return acteRepository.findById(id)
                .map(acte -> {
                    acte.setType(request.getType());
                    acte.setNumero(request.getNumero());
                    acte.setDate(request.getDate());
                    acte.setCitoyenId(request.getCitoyenId());
                    acte.setContenu(request.getContenu());
                    Acte updated = acteRepository.save(acte);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (acteRepository.existsById(id)) {
            acteRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private ActeDTO toDTO(Acte acte) {
        return new ActeDTO(
                acte.getId(),
                acte.getType(),
                acte.getNumero(),
                acte.getDate(),
                acte.getCitoyenId(),
                acte.getContenu(),
                acte.getCreatedAt(),
                acte.getUpdatedAt()
        );
    }
}