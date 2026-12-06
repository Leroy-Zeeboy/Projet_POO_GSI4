package com.example.etatCivilPlus.document.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.document.application.port.in.DocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("document-service - Gestion des documents");
    }

    @GetMapping
    public ResponseEntity<List<DocumentDTO>> findAll() {
        return ResponseEntity.ok(documentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.findById(id));
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<DocumentDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        return ResponseEntity.ok(documentService.findByCitoyenId(citoyenId));
    }

    @PostMapping
    public ResponseEntity<DocumentDTO> create(@Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> update(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return ResponseEntity.ok(documentService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/qr")
    public ResponseEntity<Map<String, Object>> genererQr(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.genererQr(id));
    }

    @PostMapping("/{id}/pdf")
    public ResponseEntity<Map<String, Object>> genererPdf(@PathVariable Long id) {
        return ResponseEntity.accepted().body(documentService.genererPdf(id));
    }
}
