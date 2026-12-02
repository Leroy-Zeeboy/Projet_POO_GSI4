package com.example.verificationservice.controller;

import com.example.verificationservice.dto.VerificationDTO;
import com.example.verificationservice.dto.VerificationRequest;
import com.example.verificationservice.model.Verification;
import com.example.verificationservice.repository.VerificationRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/verifications")
public class VerificationController {

    private final VerificationRepository verificationRepository;

    public VerificationController(VerificationRepository verificationRepository) {
        this.verificationRepository = verificationRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("verification-service - Vérification des actes et documents");
    }

    @GetMapping
    public ResponseEntity<List<VerificationDTO>> findAll() {
        List<VerificationDTO> verifications = verificationRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(verifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VerificationDTO> findById(@PathVariable Long id) {
        return verificationRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<VerificationDTO>> findByObjet(@RequestParam String typeObjet,
                                                              @RequestParam String idObjet) {
        List<VerificationDTO> verifications = verificationRepository
                .findByTypeObjetAndIdObjet(typeObjet, idObjet).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(verifications);
    }

    @PostMapping
    public ResponseEntity<VerificationDTO> create(@Valid @RequestBody VerificationRequest request) {
        Verification verification = new Verification(
                request.getTypeObjet(),
                request.getIdObjet(),
                request.getDateVerification(),
                request.getResultat(),
                request.getCommentaire()
        );
        Verification saved = verificationRepository.save(verification);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VerificationDTO> update(@PathVariable Long id, @Valid @RequestBody VerificationRequest request) {
        return verificationRepository.findById(id)
                .map(verification -> {
                    verification.setTypeObjet(request.getTypeObjet());
                    verification.setIdObjet(request.getIdObjet());
                    verification.setDateVerification(request.getDateVerification());
                    verification.setResultat(request.getResultat());
                    verification.setCommentaire(request.getCommentaire());
                    Verification updated = verificationRepository.save(verification);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (verificationRepository.existsById(id)) {
            verificationRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private VerificationDTO toDTO(Verification verification) {
        return new VerificationDTO(
                verification.getId(),
                verification.getTypeObjet(),
                verification.getIdObjet(),
                verification.getDateVerification(),
                verification.getResultat(),
                verification.getCommentaire(),
                verification.getCreatedAt()
        );
    }
}