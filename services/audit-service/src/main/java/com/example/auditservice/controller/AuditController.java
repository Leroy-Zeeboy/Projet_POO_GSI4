package com.example.auditservice.controller;

import com.example.auditservice.dto.AuditDTO;
import com.example.auditservice.dto.AuditRequest;
import com.example.auditservice.model.AuditLog;
import com.example.auditservice.repository.AuditRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit")
public class AuditController {

    private final AuditRepository auditRepository;

    public AuditController(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("audit-service - Audit et journalisation");
    }

    @GetMapping
    public ResponseEntity<List<AuditDTO>> findAll() {
        List<AuditDTO> logs = auditRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(logs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditDTO> findById(@PathVariable Long id) {
        return auditRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<AuditDTO>> findByEntite(@RequestParam String entite,
                                                        @RequestParam String idEntite) {
        List<AuditDTO> logs = auditRepository.findByEntiteAndIdEntite(entite, idEntite).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(logs);
    }

    @PostMapping
    public ResponseEntity<AuditDTO> create(@Valid @RequestBody AuditRequest request) {
        AuditLog log = new AuditLog(
                request.getAction(),
                request.getEntite(),
                request.getIdEntite(),
                request.getDateAction() != null ? request.getDateAction() : LocalDateTime.now(),
                request.getUtilisateur(),
                request.getDetails()
        );
        AuditLog saved = auditRepository.save(log);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AuditDTO> update(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        return auditRepository.findById(id)
                .map(log -> {
                    log.setAction(request.getAction());
                    log.setEntite(request.getEntite());
                    log.setIdEntite(request.getIdEntite());
                    log.setDateAction(request.getDateAction());
                    log.setUtilisateur(request.getUtilisateur());
                    log.setDetails(request.getDetails());
                    AuditLog updated = auditRepository.save(log);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (auditRepository.existsById(id)) {
            auditRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private AuditDTO toDTO(AuditLog log) {
        return new AuditDTO(
                log.getId(),
                log.getAction(),
                log.getEntite(),
                log.getIdEntite(),
                log.getDateAction(),
                log.getUtilisateur(),
                log.getDetails(),
                log.getCreatedAt()
        );
    }
}