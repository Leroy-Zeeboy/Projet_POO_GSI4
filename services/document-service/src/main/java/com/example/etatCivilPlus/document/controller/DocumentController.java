package com.example.etatCivilPlus.document.controller;

import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.document.model.*;
import com.example.etatCivilPlus.document.repository.DocumentRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentRepository documentRepository;

    public DocumentController(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("document-service - Gestion des documents");
    }

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> findAll() {
        List<DocumentDTO> documents = documentRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> findById(@PathVariable Long id) {
        return documentRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<DocumentDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        List<DocumentDTO> documents = documentRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(documents);
    }

    @PostMapping
    public ResponseEntity<DocumentDTO> create(@Valid @RequestBody DocumentRequest request) {
        if (documentRepository.existsByNumero(request.getNumero())) {
            return ResponseEntity.badRequest().build();
        }
        Document document = new Document(
                request.getType(),
                request.getNumero(),
                request.getDate(),
                request.getCitoyenId(),
                request.getCheminFichier(),
                request.getTaille(),
                request.getMimeType()
        );
        Document saved = documentRepository.save(document);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> update(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return documentRepository.findById(id)
                .map(document -> {
                    document.setType(request.getType());
                    document.setNumero(request.getNumero());
                    document.setDate(request.getDate());
                    document.setCitoyenId(request.getCitoyenId());
                    document.setCheminFichier(request.getCheminFichier());
                    document.setTaille(request.getTaille());
                    document.setMimeType(request.getMimeType());
                    Document updated = documentRepository.save(document);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (documentRepository.existsById(id)) {
            documentRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private DocumentDTO toDTO(Document document) {
        return new DocumentDTO(
                document.getId(),
                document.getType(),
                document.getNumero(),
                document.getDate(),
                document.getCitoyenId(),
                document.getCheminFichier(),
                document.getTaille(),
                document.getMimeType(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }
}