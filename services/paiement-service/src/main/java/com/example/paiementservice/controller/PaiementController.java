package com.example.paiementservice.controller;

import com.example.paiementservice.dto.PaiementDTO;
import com.example.paiementservice.dto.PaiementRequest;
import com.example.paiementservice.model.Paiement;
import com.example.paiementservice.repository.PaiementRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {

    private final PaiementRepository paiementRepository;

    public PaiementController(PaiementRepository paiementRepository) {
        this.paiementRepository = paiementRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("paiement-service - Gestion des paiements");
    }

    @GetMapping
    public ResponseEntity<List<PaiementDTO>> findAll() {
        List<PaiementDTO> paiements = paiementRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(paiements);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaiementDTO> findById(@PathVariable Long id) {
        return paiementRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<PaiementDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        List<PaiementDTO> paiements = paiementRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(paiements);
    }

    @PostMapping
    public ResponseEntity<PaiementDTO> create(@Valid @RequestBody PaiementRequest request) {
        if (paiementRepository.existsByReference(request.getReference())) {
            return ResponseEntity.badRequest().build();
        }
        Paiement paiement = new Paiement(
                request.getReference(),
                request.getMontant(),
                request.getDevise(),
                request.getDatePaiement(),
                request.getCitoyenId(),
                request.getStatut() != null ? request.getStatut() : "EN_ATTENTE",
                request.getModePaiement()
        );
        Paiement saved = paiementRepository.save(paiement);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PaiementDTO> update(@PathVariable Long id, @Valid @RequestBody PaiementRequest request) {
        return paiementRepository.findById(id)
                .map(paiement -> {
                    paiement.setReference(request.getReference());
                    paiement.setMontant(request.getMontant());
                    paiement.setDevise(request.getDevise());
                    paiement.setDatePaiement(request.getDatePaiement());
                    paiement.setCitoyenId(request.getCitoyenId());
                    paiement.setStatut(request.getStatut());
                    paiement.setModePaiement(request.getModePaiement());
                    Paiement updated = paiementRepository.save(paiement);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (paiementRepository.existsById(id)) {
            paiementRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private PaiementDTO toDTO(Paiement paiement) {
        return new PaiementDTO(
                paiement.getId(),
                paiement.getReference(),
                paiement.getMontant(),
                paiement.getDevise(),
                paiement.getDatePaiement(),
                paiement.getCitoyenId(),
                paiement.getStatut(),
                paiement.getModePaiement(),
                paiement.getCreatedAt(),
                paiement.getUpdatedAt()
        );
    }
}