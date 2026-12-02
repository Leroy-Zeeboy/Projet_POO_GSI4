package com.example.etatCivilPlus.citoyen.controller;

import com.example.etatCivilPlus.citoyen.dto.CitoyenDTO;
import com.example.etatCivilPlus.citoyen.dto.CitoyenRequest;
import com.example.etatCivilPlus.citoyen.model.Citoyen;
import com.example.etatCivilPlus.citoyen.repository.CitoyenRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/citoyens")
public class CitoyenController {

    private final CitoyenRepository citoyenRepository;

    public CitoyenController(CitoyenRepository citoyenRepository) {
        this.citoyenRepository = citoyenRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("citoyen-service - Gestion des citoyens");
    }

    @GetMapping
    public ResponseEntity<List<CitoyenDTO>> findAll() {
        List<CitoyenDTO> citoyens = citoyenRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citoyens);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CitoyenDTO> findById(@PathVariable Long id) {
        return citoyenRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CitoyenDTO>> searchByNom(@RequestParam String nom) {
        List<CitoyenDTO> citoyens = citoyenRepository.findByNomContainingIgnoreCase(nom).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(citoyens);
    }

    @PostMapping
    public ResponseEntity<CitoyenDTO> create(@Valid @RequestBody CitoyenRequest request) {
        if (citoyenRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().build();
        }
        Citoyen citoyen = new Citoyen(
                request.getNom(),
                request.getPrenoms(),
                request.getDateNaissance(),
                request.getLieuNaissance(),
                request.getSexe(),
                request.getNationalite(),
                request.getAdresse(),
                request.getEmail(),
                request.getTelephone()
        );
        Citoyen saved = citoyenRepository.save(citoyen);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitoyenDTO> update(@PathVariable Long id, @Valid @RequestBody CitoyenRequest request) {
        return citoyenRepository.findById(id)
                .map(citoyen -> {
                    citoyen.setNom(request.getNom());
                    citoyen.setPrenoms(request.getPrenoms());
                    citoyen.setDateNaissance(request.getDateNaissance());
                    citoyen.setLieuNaissance(request.getLieuNaissance());
                    citoyen.setSexe(request.getSexe());
                    citoyen.setNationalite(request.getNationalite());
                    citoyen.setAdresse(request.getAdresse());
                    citoyen.setEmail(request.getEmail());
                    citoyen.setTelephone(request.getTelephone());
                    Citoyen updated = citoyenRepository.save(citoyen);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (citoyenRepository.existsById(id)) {
            citoyenRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private CitoyenDTO toDTO(Citoyen citoyen) {
        return new CitoyenDTO(
                citoyen.getId(),
                citoyen.getNom(),
                citoyen.getPrenoms(),
                citoyen.getDateNaissance(),
                citoyen.getLieuNaissance(),
                citoyen.getSexe(),
                citoyen.getNationalite(),
                citoyen.getAdresse(),
                citoyen.getEmail(),
                citoyen.getTelephone(),
                citoyen.getCreatedAt(),
                citoyen.getUpdatedAt()
        );
    }
}