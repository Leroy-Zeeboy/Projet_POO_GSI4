package com.example.etatCivilPlus.document.controller;

import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.document.model.*;
import com.example.etatCivilPlus.document.repository.DocumentRepository;
import com.example.etatCivilPlus.document.service.QrCodeService;
import com.example.etatCivilPlus.document.storage.MinioObjectStorage;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.clients.ActeClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentRepository documentRepository;
    private final QrCodeService qrCodeService;
    private final MinioObjectStorage objectStorage;
    private final OutboxWriter outboxWriter;
    private final ActeClient acteClient;

    public DocumentController(DocumentRepository documentRepository, QrCodeService qrCodeService,
                              MinioObjectStorage objectStorage, OutboxWriter outboxWriter,
                              ActeClient acteClient) {
        this.documentRepository = documentRepository;
        this.qrCodeService = qrCodeService;
        this.objectStorage = objectStorage;
        this.outboxWriter = outboxWriter;
        this.acteClient = acteClient;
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
    @Transactional
    public ResponseEntity<DocumentDTO> create(@Valid @RequestBody DocumentRequest request) {
        if (request.acteId() != null) {
            verifierActe(request.acteId(), request.citoyenId());
        }
        if (documentRepository.existsByNumero(request.numero())) {
            return ResponseEntity.badRequest().build();
        }
        Document document = new Document(
                request.type(),
                request.numero(),
                request.date(),
                request.citoyenId(),
                request.cheminFichier(),
                request.taille(),
                request.mimeType()
        );
        document.setActeId(request.acteId());
        Document saved = documentRepository.save(document);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DocumentDTO> update(@PathVariable Long id, @Valid @RequestBody DocumentRequest request) {
        return documentRepository.findById(id)
                .map(document -> {
                    document.setType(request.type());
                    document.setNumero(request.numero());
                    document.setDate(request.date());
                    document.setCitoyenId(request.citoyenId());
                    if (request.acteId() != null) {
                        verifierActe(request.acteId(), request.citoyenId());
                    }
                    document.setActeId(request.acteId());
                    document.setCheminFichier(request.cheminFichier());
                    document.setTaille(request.taille());
                    document.setMimeType(request.mimeType());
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

    @PostMapping("/{id}/qr")
    @Transactional
    public ResponseEntity<Map<String, Object>> genererQr(@PathVariable Long id) {
        return documentRepository.findById(id).map(document -> {
            String payload = "etatcivil://acte/" + document.getNumero();
            String reference = "qr/" + document.getId() + ".png";
            objectStorage.store(reference, qrCodeService.generate(payload), "image/png");
            document.setCheminFichier(reference);
            document.setMimeType("image/png");
            documentRepository.save(document);
            return ResponseEntity.ok(Map.<String, Object>of("payload", payload, "reference", reference));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/pdf")
    @Transactional
    public ResponseEntity<Map<String, Object>> genererPdf(@PathVariable Long id) {
        return documentRepository.findById(id).map(document -> {
            ActeClient.ActeView acte = document.getActeId() == null
                    ? null : verifierActe(document.getActeId(), document.getCitoyenId());
            outboxWriter.enqueueCommand("document-service", "document.pdf.generate", "generation.pdf",
                    EventPayload.of("documentId", document.getId(),
                            "acteId", acte == null ? document.getActeId() : acte.id(),
                            "numeroNational", acte == null ? null : acte.numeroNational(),
                            "numeroActe", document.getNumero(),
                            "typeActe", document.getType(),
                            "citoyenId", document.getCitoyenId(),
                            "dateActe", acte == null ? document.getDate() : acte.date()));
            return ResponseEntity.accepted().body(Map.<String, Object>of("documentId", id, "statut", "EN_ATTENTE"));
        }).orElse(ResponseEntity.notFound().build());
    }

    private DocumentDTO toDTO(Document document) {
        return new DocumentDTO(
                document.getId(),
                document.getType(),
                document.getNumero(),
                document.getDate(),
                document.getCitoyenId(),
                document.getActeId(),
                document.getCheminFichier(),
                document.getTaille(),
                document.getMimeType(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }

    private ActeClient.ActeView verifierActe(String acteId, String citoyenId) {
        ActeClient.ActeView acte = InterserviceCalls.call("acte-service", () -> acteClient.getById(acteId));
        if (!citoyenId.equals(acte.citoyenId())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.CONFLICT, "The act belongs to a different citizen");
        }
        if (!acte.immuable() || !"ACTIF".equals(acte.statutValidite())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.CONFLICT, "Only a signed and active act can have a generated copy");
        }
        return acte;
    }
}