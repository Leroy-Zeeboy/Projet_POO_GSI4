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
import java.util.Locale;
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
        if (citoyenRepository.existsByEmail(request.email())) {
            return ResponseEntity.badRequest().build();
        }
        Citoyen citoyen = new Citoyen(
                request.nom(),
                request.prenoms(),
                request.dateNaissance(),
                request.lieuNaissance(),
                request.sexe(),
                request.nationalite(),
                request.adresse(),
                request.email(),
                request.telephone()
        );
        Citoyen saved = citoyenRepository.save(citoyen);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CitoyenDTO> update(@PathVariable Long id, @Valid @RequestBody CitoyenRequest request) {
        return citoyenRepository.findById(id)
                .map(citoyen -> {
                    citoyen.setNom(request.nom());
                    citoyen.setPrenoms(request.prenoms());
                    citoyen.setDateNaissance(request.dateNaissance());
                    citoyen.setLieuNaissance(request.lieuNaissance());
                    citoyen.setSexe(request.sexe());
                    citoyen.setNationalite(request.nationalite());
                    citoyen.setAdresse(request.adresse());
                    citoyen.setEmail(request.email());
                    citoyen.setTelephone(request.telephone());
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

    @GetMapping("/doublons")
    public ResponseEntity<List<CitoyenDTO>> rechercherDoublons(
            @RequestParam String nom,
            @RequestParam(required = false) java.time.LocalDate dateNaissance,
            @RequestParam(required = false) String lieuNaissance) {
        String nomNormalise = nom.trim().toLowerCase(Locale.ROOT);
        List<CitoyenDTO> suspects = citoyenRepository.findAll().stream()
                .filter(c -> c.getNom().toLowerCase(Locale.ROOT).contains(nomNormalise))
                .filter(c -> dateNaissance == null || dateNaissance.equals(c.getDateNaissance()))
                .filter(c -> lieuNaissance == null || c.getLieuNaissance().equalsIgnoreCase(lieuNaissance.trim()))
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(suspects);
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