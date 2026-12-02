package com.example.etatCivilPlus.declaration.controller;

import com.example.etatCivilPlus.declaration.dto.DeclarationDTO;
import com.example.etatCivilPlus.declaration.dto.DeclarationRequest;
import com.example.etatCivilPlus.declaration.model.Declaration;
import com.example.etatCivilPlus.declaration.repository.DeclarationRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/declarations")
public class DeclarationController {

    private final DeclarationRepository declarationRepository;

    public DeclarationController(DeclarationRepository declarationRepository) {
        this.declarationRepository = declarationRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("declaration-service - Gestion des déclarations d'état civil");
    }

    @GetMapping
    public ResponseEntity<List<DeclarationDTO>> findAll() {
        List<DeclarationDTO> declarations = declarationRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(declarations);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeclarationDTO> findById(@PathVariable Long id) {
        return declarationRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<DeclarationDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        List<DeclarationDTO> declarations = declarationRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(declarations);
    }

    @PostMapping
    public ResponseEntity<DeclarationDTO> create(@Valid @RequestBody DeclarationRequest request) {
        if (declarationRepository.existsByNumero(request.getNumero())) {
            return ResponseEntity.badRequest().build();
        }
        Declaration declaration = new Declaration(
                request.getType(),
                request.getNumero(),
                request.getDateDeclaration(),
                request.getCitoyenId(),
                request.getContenu(),
                request.getStatut() != null ? request.getStatut() : "EN_COURS"
        );
        Declaration saved = declarationRepository.save(declaration);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeclarationDTO> update(@PathVariable Long id, @Valid @RequestBody DeclarationRequest request) {
        return declarationRepository.findById(id)
                .map(declaration -> {
                    declaration.setType(request.getType());
                    declaration.setNumero(request.getNumero());
                    declaration.setDateDeclaration(request.getDateDeclaration());
                    declaration.setCitoyenId(request.getCitoyenId());
                    declaration.setContenu(request.getContenu());
                    declaration.setStatut(request.getStatut());
                    Declaration updated = declarationRepository.save(declaration);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (declarationRepository.existsById(id)) {
            declarationRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private DeclarationDTO toDTO(Declaration declaration) {
        return new DeclarationDTO(
                declaration.getId(),
                declaration.getType(),
                declaration.getNumero(),
                declaration.getDateDeclaration(),
                declaration.getCitoyenId(),
                declaration.getContenu(),
                declaration.getStatut(),
                declaration.getCreatedAt(),
                declaration.getUpdatedAt()
        );
    }
}