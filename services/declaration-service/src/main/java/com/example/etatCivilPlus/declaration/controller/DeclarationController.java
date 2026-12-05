package com.example.etatCivilPlus.declaration.controller;

import com.example.etatCivilPlus.declaration.dto.DeclarationDTO;
import com.example.etatCivilPlus.declaration.dto.DeclarationRequest;
import com.example.etatCivilPlus.declaration.model.Declaration;
import com.example.etatCivilPlus.declaration.repository.DeclarationRepository;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.DocumentClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/declarations")
public class DeclarationController {

    private final DeclarationRepository declarationRepository;
    private final OutboxWriter outboxWriter;
    private final CitoyenClient citoyenClient;
    private final DocumentClient documentClient;
    private final ReferentielClient referentielClient;

    public DeclarationController(DeclarationRepository declarationRepository, OutboxWriter outboxWriter,
                                 CitoyenClient citoyenClient, DocumentClient documentClient,
                                 ReferentielClient referentielClient) {
        this.declarationRepository = declarationRepository;
        this.outboxWriter = outboxWriter;
        this.citoyenClient = citoyenClient;
        this.documentClient = documentClient;
        this.referentielClient = referentielClient;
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
    @Transactional
    public ResponseEntity<DeclarationDTO> create(@Valid @RequestBody DeclarationRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeDeclaration(request.type());
        if (declarationRepository.existsByNumero(request.numero())) {
            return ResponseEntity.badRequest().build();
        }
        Declaration declaration = new Declaration(
                request.type(),
                request.numero(),
                request.dateDeclaration(),
                request.citoyenId(),
                request.contenu(),
                request.statut() != null ? request.statut() : "EN_COURS"
        );
        if ("NAISSANCE".equalsIgnoreCase(declaration.getType())) {
            declaration.setDateLimiteLegale(declaration.getDateDeclaration().plusDays(90));
        }
        Declaration saved = declarationRepository.save(declaration);
        publierEvenementDeclaration(saved, citoyen);
        publierAudit(saved, "CREATION");
        publierNotification(citoyen, saved, "Nouvelle declaration recue");
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<DeclarationDTO> update(@PathVariable Long id, @Valid @RequestBody DeclarationRequest request) {
        verifierTypeDeclaration(request.type());
        return declarationRepository.findById(id)
                .map(declaration -> {
                    declaration.setType(request.type());
                    declaration.setNumero(request.numero());
                    declaration.setDateDeclaration(request.dateDeclaration());
                    declaration.setCitoyenId(request.citoyenId());
                    declaration.setContenu(request.contenu());
                    declaration.setStatut(request.statut());
                    Declaration updated = declarationRepository.save(declaration);
                    publierAudit(updated, "MODIFICATION");
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Declaration declaration = declarationRepository.findById(id).orElse(null);
        if (declaration == null) {
            return ResponseEntity.notFound().build();
        }
        publierAudit(declaration, "SUPPRESSION");
        declarationRepository.delete(declaration);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/instruction")
    @Transactional
    public ResponseEntity<DeclarationDTO> instruire(@PathVariable Long id) {
        return transition(id, "EN_CONTROLE", null);
    }

    @PostMapping("/{id}/complement")
    @Transactional
    public ResponseEntity<DeclarationDTO> demanderComplement(@PathVariable Long id,
                                                              @RequestBody(required = false) Map<String, String> body) {
        return transition(id, "COMPLEMENT_DEMANDE", body == null ? null : body.get("motif"));
    }

    @PostMapping("/{id}/validation")
    @Transactional
    public ResponseEntity<DeclarationDTO> valider(@PathVariable Long id) {
        Declaration declaration = declarationRepository.findById(id).orElse(null);
        if (declaration == null) {
            return ResponseEntity.notFound().build();
        }
        List<DocumentClient.DocumentView> documents = InterserviceCalls.call(
                "document-service", () -> documentClient.findByCitoyenId(declaration.getCitoyenId()));
        return transition(id, "PRETE_A_SIGNER", null, documents);
    }

    @PostMapping("/{id}/rejet")
    @Transactional
    public ResponseEntity<DeclarationDTO> rejeter(@PathVariable Long id,
                                                   @RequestBody(required = false) Map<String, String> body) {
        String motif = body == null ? null : body.get("motif");
        if (motif == null || motif.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return transition(id, "REJETEE", motif);
    }

    @PostMapping("/sync")
    @Transactional
    public ResponseEntity<DeclarationDTO> synchroniser(@Valid @RequestBody DeclarationRequest request,
                                                        @RequestHeader(value = "Idempotency-Key", required = false) String key) {
        if (key != null) {
            Declaration existing = declarationRepository.findAll().stream()
                    .filter(d -> key.equals(d.getSourceSynchro())).findFirst().orElse(null);
            if (existing != null) {
                return ResponseEntity.ok(toDTO(existing));
            }
        }
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeDeclaration(request.type());
        Declaration declaration = new Declaration(
                request.type(), request.numero(), request.dateDeclaration(),
                request.citoyenId(), request.contenu(), "SOUMISE");
        declaration.setSourceSynchro(key == null ? "OFFLINE" : key);
        declaration.setDateLimiteLegale(calculerDateLimite(declaration));
        Declaration saved = declarationRepository.save(declaration);
        publierEvenementDeclaration(saved, citoyen);
        publierAudit(saved, "SYNCHRONISATION");
        publierNotification(citoyen, saved, "Declaration synchronisee");
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @Transactional
    private ResponseEntity<DeclarationDTO> transition(Long id, String statut, String motif) {
        return transition(id, statut, motif, List.of());
    }

    private ResponseEntity<DeclarationDTO> transition(Long id, String statut, String motif,
                                                       List<DocumentClient.DocumentView> documents) {
        return declarationRepository.findById(id).map(declaration -> {
            declaration.setStatut(statut);
            declaration.setMotifRejet(motif);
            if (declaration.getDateLimiteLegale() == null) {
                declaration.setDateLimiteLegale(calculerDateLimite(declaration));
            }
            Declaration updated = declarationRepository.save(declaration);
            publierAudit(updated, statut);
            if (!documents.isEmpty()) {
                publierAuditDocuments(updated, documents);
            }
            return ResponseEntity.ok(toDTO(updated));
        }).orElse(ResponseEntity.notFound().build());
    }

    private void publierEvenementDeclaration(Declaration declaration, CitoyenClient.CitoyenView citoyen) {
        String eventType = switch (declaration.getType().toUpperCase(java.util.Locale.ROOT)) {
            case "NAISSANCE" -> EventTypes.NAISSANCE_DECLAREE;
            case "DECES" -> EventTypes.DECES_DECLARE;
            case "MARIAGE" -> EventTypes.MARIAGE_DECLARE;
            default -> null;
        };
        if (eventType != null) {
            outboxWriter.enqueueEvent("declaration-service", eventType, EventPayload.of(
                    "declarationId", declaration.getId(),
                    "type", declaration.getType(),
                    "numero", declaration.getNumero(),
                    "dateDeclaration", declaration.getDateDeclaration(),
                    "citoyenId", declaration.getCitoyenId(),
                    "statut", declaration.getStatut(),
                    "citoyen", EventPayload.of(
                            "nom", citoyen.nom(),
                            "prenoms", citoyen.prenoms(),
                            "dateNaissance", citoyen.dateNaissance(),
                            "lieuNaissance", citoyen.lieuNaissance()
                    )
            ));
        }
    }

    private CitoyenClient.CitoyenView chargerCitoyen(String citoyenId) {
        return InterserviceCalls.call("citoyen-service", () -> citoyenClient.getById(citoyenId));
    }

    private void verifierTypeDeclaration(String type) {
        List<ReferentielClient.ReferentielView> types = InterserviceCalls.call(
                "referentiel-service", () -> referentielClient.findByCategorie("TYPE_ACTE"));
        if (!types.isEmpty() && types.stream().noneMatch(reference ->
                Boolean.TRUE.equals(reference.actif()) && type.equalsIgnoreCase(reference.code()))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The declaration type is not active in referentiel-service");
        }
    }

    private void publierAuditDocuments(Declaration declaration, List<DocumentClient.DocumentView> documents) {
        List<Map<String, Object>> references = documents.stream()
                .map(document -> EventPayload.of(
                        "documentId", document.id(),
                        "numero", document.numero(),
                        "type", document.type(),
                        "mimeType", document.mimeType()
                ))
                .toList();
        outboxWriter.enqueueEvent("declaration-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Declaration",
                "aggregateId", declaration.getId(),
                "action", "VALIDATION_PIECES_JUSTIFICATIVES",
                "documents", references
        ));
    }

    private void publierNotification(CitoyenClient.CitoyenView citoyen, Declaration declaration, String sujet) {
        Map<String, Object> payload = EventPayload.of(
                "destinataire", citoyen.prenoms() + " " + citoyen.nom(),
                "citoyenId", citoyen.id(),
                "email", citoyen.email(),
                "telephone", citoyen.telephone(),
                "sujet", sujet,
                "contenu", "Votre declaration " + declaration.getNumero() + " est enregistree."
        );
        if (citoyen.telephone() != null && !citoyen.telephone().isBlank()) {
            outboxWriter.enqueueCommand("declaration-service", "notification.sms.send", "notifications.sms", payload);
        }
        if (citoyen.email() != null && !citoyen.email().isBlank()) {
            outboxWriter.enqueueCommand("declaration-service", "notification.email.send", "notifications.email", payload);
        }
    }

    private void publierAudit(Declaration declaration, String action) {
        outboxWriter.enqueueEvent("declaration-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Declaration",
                "aggregateId", declaration.getId(),
                "action", action,
                "citoyenId", declaration.getCitoyenId(),
                "type", declaration.getType(),
                "numero", declaration.getNumero()
        ));
    }

    private java.time.LocalDate calculerDateLimite(Declaration declaration) {
        if (!"NAISSANCE".equalsIgnoreCase(declaration.getType())) {
            return null;
        }
        return declaration.getDateDeclaration().plusDays(90);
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
                declaration.getActeId(),
                declaration.getCreatedAt(),
                declaration.getUpdatedAt()
        );
    }
}