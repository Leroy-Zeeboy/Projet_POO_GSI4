package com.example.etatCivilPlus.acte.controller;

import com.example.etatCivilPlus.acte.dto.ActeDTO;
import com.example.etatCivilPlus.acte.dto.ActeRequest;
import com.example.etatCivilPlus.acte.dto.MentionRequest;
import com.example.etatCivilPlus.acte.model.*;
import com.example.etatCivilPlus.acte.repository.ActeMentionRepository;
import com.example.etatCivilPlus.acte.repository.ActeRepository;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.DeclarationClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/actes")
public class ActeController {

    private final ActeRepository acteRepository;
    private final ActeMentionRepository mentionRepository;
    private final OutboxWriter outboxWriter;
    private final CitoyenClient citoyenClient;
    private final DeclarationClient declarationClient;
    private final ReferentielClient referentielClient;

    public ActeController(ActeRepository acteRepository, ActeMentionRepository mentionRepository,
                          OutboxWriter outboxWriter, CitoyenClient citoyenClient,
                          DeclarationClient declarationClient, ReferentielClient referentielClient) {
        this.acteRepository = acteRepository;
        this.mentionRepository = mentionRepository;
        this.outboxWriter = outboxWriter;
        this.citoyenClient = citoyenClient;
        this.declarationClient = declarationClient;
        this.referentielClient = referentielClient;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("acte-service - Gestion des actes d'état civil");
    }

    @GetMapping
    public ResponseEntity<List<ActeDTO>> findAll() {
        List<ActeDTO> actes = acteRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(actes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActeDTO> findById(@PathVariable Long id) {
        return acteRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/citoyen/{citoyenId}")
    public ResponseEntity<List<ActeDTO>> findByCitoyenId(@PathVariable String citoyenId) {
        List<ActeDTO> actes = acteRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(actes);
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ActeDTO> create(@Valid @RequestBody ActeRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeActe(request.type());
        if (request.declarationId() != null) {
            verifierDeclaration(request.declarationId(), request.citoyenId());
        }
        if (acteRepository.existsByNumero(request.numero())) {
            return ResponseEntity.badRequest().build();
        }
        Acte acte = new Acte(
                request.type(),
                request.numero(),
                request.date(),
                request.citoyenId(),
                request.contenu()
        );
        acte.setDeclarationId(request.declarationId());
        Acte saved = acteRepository.save(acte);
        publierAudit(saved, "CREATION");
        publierNotification(citoyen, saved, "Nouvel acte cree");
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<ActeDTO> update(@PathVariable Long id, @Valid @RequestBody ActeRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeActe(request.type());
        if (request.declarationId() != null) {
            verifierDeclaration(request.declarationId(), request.citoyenId());
        }
        java.util.Optional<Acte> existing = acteRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Acte acte = existing.get();
        if (acte.isImmuable()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        acte.setType(request.type());
        acte.setNumero(request.numero());
        acte.setDate(request.date());
        acte.setCitoyenId(request.citoyenId());
        acte.setContenu(request.contenu());
        acte.setDeclarationId(request.declarationId());
        Acte updated = acteRepository.save(acte);
        publierAudit(updated, "MODIFICATION");
        publierNotification(citoyen, updated, "Acte mis a jour");
        return ResponseEntity.ok(toDTO(updated));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        java.util.Optional<Acte> existing = acteRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        if (existing.get().isImmuable()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        publierAudit(existing.get(), "SUPPRESSION");
        acteRepository.delete(existing.get());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/signature")
    @Transactional
    public ResponseEntity<ActeDTO> signer(@PathVariable Long id,
                                         @RequestBody(required = false) Map<String, String> body) {
        java.util.Optional<Acte> existing = acteRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Acte acte = existing.get();
        if (acte.isImmuable()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(acte.getCitoyenId());
        if (acte.getDeclarationId() != null) {
            verifierDeclaration(acte.getDeclarationId(), acte.getCitoyenId());
        }
        String numeroNational;
        do {
            numeroNational = "CM-" + UUID.randomUUID();
        } while (acteRepository.existsByNumeroNational(numeroNational));
        acte.setNumeroNational(numeroNational);
        acte.setDateSignature(java.time.LocalDateTime.now());
        acte.setOfficierSignataireId(body == null ? null : body.get("officierSignataireId"));
        acte.setQrCodeUrl("/api/verifications/" + numeroNational);
        acte.setStatutValidite("ACTIF");
        acte.setImmuable(true);
        Acte signed = acteRepository.saveAndFlush(acte);
        outboxWriter.enqueueEvent("acte-service", EventTypes.ACTE_SIGNE, EventPayload.of(
                "acteId", signed.getId(),
                "declarationId", signed.getDeclarationId(),
                "citoyenId", signed.getCitoyenId(),
                "numero", signed.getNumero(),
                "numeroNational", signed.getNumeroNational(),
                "type", signed.getType(),
                "dateSignature", signed.getDateSignature(),
                "statutValidite", signed.getStatutValidite()
        ));
        publierAudit(signed, "SIGNATURE");
        publierNotification(citoyen, signed, "Votre acte a ete signe");
        outboxWriter.enqueueCommand("acte-service", "document.pdf.generate", "generation.pdf",
                EventPayload.of("acteId", signed.getId(), "numeroNational", signed.getNumeroNational(),
                        "numeroActe", signed.getNumero(), "typeActe", signed.getType(),
                        "citoyenId", signed.getCitoyenId(), "declarationId", signed.getDeclarationId(),
                        "dateActe", signed.getDate()));
        return ResponseEntity.ok(toDTO(signed));
    }

    @PostMapping("/{id}/revocation")
    @Transactional
    public ResponseEntity<ActeDTO> revoquer(@PathVariable Long id) {
        java.util.Optional<Acte> existing = acteRepository.findById(id);
        if (existing.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        Acte acte = existing.get();
        if (!acte.isImmuable()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        acte.setStatutValidite("REVOQUE");
        Acte revoked = acteRepository.saveAndFlush(acte);
        outboxWriter.enqueueEvent("acte-service", EventTypes.ACTE_REVOQUE, EventPayload.of(
                "acteId", revoked.getId(),
                "numeroNational", revoked.getNumeroNational(),
                "citoyenId", revoked.getCitoyenId(),
                "statutValidite", revoked.getStatutValidite()
        ));
        publierAudit(revoked, "REVOCATION");
        return ResponseEntity.ok(toDTO(revoked));
    }

    @PostMapping("/{id}/mentions")
    @Transactional
    public ResponseEntity<Map<String, Object>> ajouterMention(
            @PathVariable Long id, @Valid @RequestBody MentionRequest request) {
        return acteRepository.findById(id).map(acte -> {
            ActeMention mention = new ActeMention(acte, request.texte(), request.type());
            ActeMention saved = mentionRepository.save(mention);
            Map<String, Object> payload = EventPayload.of(
                    "mentionId", saved.getId(),
                    "acteId", acte.getId(),
                    "numeroNational", acte.getNumeroNational(),
                    "type", saved.getType(),
                    "texte", saved.getTexte(),
                    "dateAjout", saved.getCreatedAt()
            );
            outboxWriter.enqueueEvent("acte-service", EventTypes.MENTION_AJOUTEE, payload);
            publierAudit(acte, "MENTION_AJOUTEE");
            return ResponseEntity.ok(payload);
        }).orElse(ResponseEntity.notFound().build());
    }

    private void publierAudit(Acte acte, String action) {
        outboxWriter.enqueueEvent("acte-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Acte",
                "aggregateId", acte.getId(),
                "action", action,
                "numero", acte.getNumero(),
                "numeroNational", acte.getNumeroNational(),
                "citoyenId", acte.getCitoyenId()
        ));
    }

    private ActeDTO toDTO(Acte acte) {
        return new ActeDTO(
                acte.getId(),
                acte.getType(),
                acte.getNumero(),
                acte.getDate(),
                acte.getCitoyenId(),
                acte.getContenu(),
                acte.getCreatedAt(),
                acte.getUpdatedAt(),
                acte.getDeclarationId(),
                acte.getNumeroNational(),
                acte.getQrCodeUrl(),
                acte.getDateSignature(),
                acte.getOfficierSignataireId(),
                acte.isImmuable(),
                acte.getStatutValidite()
        );
    }

    private CitoyenClient.CitoyenView chargerCitoyen(String citoyenId) {
        return InterserviceCalls.call("citoyen-service", () -> citoyenClient.getById(citoyenId));
    }

    private void verifierTypeActe(String type) {
        List<ReferentielClient.ReferentielView> types = InterserviceCalls.call(
                "referentiel-service", () -> referentielClient.findByCategorie("TYPE_ACTE"));
        if (!types.isEmpty() && types.stream().noneMatch(reference ->
                Boolean.TRUE.equals(reference.actif()) && type.equalsIgnoreCase(reference.code()))) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "The act type is not active in referentiel-service");
        }
    }

    private void verifierDeclaration(String declarationId, String citoyenId) {
        long id;
        try {
            id = Long.parseLong(declarationId);
        } catch (NumberFormatException exception) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "declarationId must be numeric", exception);
        }
        DeclarationClient.DeclarationView declaration =
                InterserviceCalls.call("declaration-service", () -> declarationClient.getById(id));
        if (!"PRETE_A_SIGNER".equals(declaration.statut())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.CONFLICT, "The declaration is not ready to be signed");
        }
        if (!citoyenId.equals(declaration.citoyenId())) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.CONFLICT, "The declaration belongs to a different citizen");
        }
    }

    private void publierNotification(CitoyenClient.CitoyenView citoyen, Acte acte, String sujet) {
        Map<String, Object> payload = EventPayload.of(
                "destinataire", citoyen.prenoms() + " " + citoyen.nom(),
                "citoyenId", citoyen.id(),
                "email", citoyen.email(),
                "telephone", citoyen.telephone(),
                "sujet", sujet,
                "contenu", "Votre acte " + acte.getNumero() + " a ete traite."
        );
        if (citoyen.telephone() != null && !citoyen.telephone().isBlank()) {
            outboxWriter.enqueueCommand("acte-service", "notification.sms.send", "notifications.sms", payload);
        }
        if (citoyen.email() != null && !citoyen.email().isBlank()) {
            outboxWriter.enqueueCommand("acte-service", "notification.email.send", "notifications.email", payload);
        }
    }

}