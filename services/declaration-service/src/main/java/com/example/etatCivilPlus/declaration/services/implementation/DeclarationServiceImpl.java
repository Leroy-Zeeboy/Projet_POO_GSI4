package com.example.etatCivilPlus.declaration.services.implementation;

import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import com.example.etatCivilPlus.declaration.dto.DeclarationDTO;
import com.example.etatCivilPlus.declaration.dto.DeclarationRequest;
import com.example.etatCivilPlus.declaration.dto.DeclarationSyncResult;
import com.example.etatCivilPlus.declaration.enums.DeclarationAuditAction;
import com.example.etatCivilPlus.declaration.enums.DeclarationErrorCode;
import com.example.etatCivilPlus.declaration.enums.DeclarationSource;
import com.example.etatCivilPlus.declaration.enums.DeclarationStatus;
import com.example.etatCivilPlus.declaration.enums.DeclarationType;
import com.example.etatCivilPlus.declaration.model.Declaration;
import com.example.etatCivilPlus.declaration.repository.DeclarationRepository;
import com.example.etatCivilPlus.declaration.services.interfaces.DeclarationService;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.BusinessEvent;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.exceptions.AppException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DeclarationServiceImpl implements DeclarationService {
    private final DeclarationRepository repository;
    private final OutboxWriter outboxWriter;
    private final CitoyenClient citoyenClient;
    private final ReferentielClient referentielClient;

    public DeclarationServiceImpl(DeclarationRepository repository, OutboxWriter outboxWriter,
                                  CitoyenClient citoyenClient, ReferentielClient referentielClient) {
        this.repository = repository;
        this.outboxWriter = outboxWriter;
        this.citoyenClient = citoyenClient;
        this.referentielClient = referentielClient;
    }

    @Override
    public List<DeclarationDTO> findAll() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public DeclarationDTO findById(Long id) {
        return toDTO(repository.findById(id).orElseThrow(() -> new AppException(DeclarationErrorCode.NOT_FOUND, id)));
    }

    @Override
    public List<DeclarationDTO> findByCitoyenId(String citoyenId) {
        return repository.findByCitoyenId(citoyenId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DeclarationDTO create(DeclarationRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeDeclaration(request.type());
        if (repository.existsByNumero(request.numero())) {
            throw new AppException(DeclarationErrorCode.NUMBER_ALREADY_EXISTS);
        }
        Declaration declaration = new Declaration(request.type(), request.numero(), request.dateDeclaration(),
                request.citoyenId(), request.contenu(),
                request.statut() == null ? DeclarationStatus.EN_COURS.name() : request.statut());
        declaration.setDateLimiteLegale(calculerDateLimite(declaration));
        Declaration saved = repository.save(declaration);
        publierEvenementDeclaration(saved, citoyen);
        publierAudit(saved, DeclarationAuditAction.CREATION.name());
        publierNotification(citoyen, saved, "Nouvelle declaration recue");
        return toDTO(saved);
    }

    @Override
    @Transactional
    public DeclarationDTO update(Long id, DeclarationRequest request) {
        verifierTypeDeclaration(request.type());
        Declaration declaration = repository.findById(id)
                .orElseThrow(() -> new AppException(DeclarationErrorCode.NOT_FOUND, id));
        declaration.setType(request.type());
        declaration.setNumero(request.numero());
        declaration.setDateDeclaration(request.dateDeclaration());
        declaration.setCitoyenId(request.citoyenId());
        declaration.setContenu(request.contenu());
        declaration.setStatut(request.statut());
        Declaration updated = repository.save(declaration);
        publierAudit(updated, DeclarationAuditAction.MODIFICATION.name());
        return toDTO(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Declaration declaration = repository.findById(id)
                .orElseThrow(() -> new AppException(DeclarationErrorCode.NOT_FOUND, id));
        publierAudit(declaration, DeclarationAuditAction.SUPPRESSION.name());
        repository.delete(declaration);
    }

    @Override
    @Transactional
    public DeclarationDTO instruire(Long id) {
        return transition(id, DeclarationStatus.EN_CONTROLE, null);
    }

    @Override
    @Transactional
    public DeclarationDTO demanderComplement(Long id, String motif) {
        return transition(id, DeclarationStatus.COMPLEMENT_DEMANDE, motif);
    }

    @Override
    @Transactional
    public DeclarationDTO valider(Long id) {
        return transition(id, DeclarationStatus.PRETE_A_SIGNER, null);
    }

    @Override
    @Transactional
    public DeclarationDTO rejeter(Long id, String motif) {
        if (motif == null || motif.isBlank()) {
            throw new AppException(DeclarationErrorCode.REJECTION_REASON_REQUIRED);
        }
        return transition(id, DeclarationStatus.REJETEE, motif);
    }

    @Override
    @Transactional
    public DeclarationSyncResult synchroniser(DeclarationRequest request, String idempotencyKey) {
        if (idempotencyKey != null) {
            Declaration existing = repository.findBySourceSynchro(idempotencyKey).orElse(null);
            if (existing != null) return new DeclarationSyncResult(toDTO(existing), false);
        }
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeDeclaration(request.type());
        Declaration declaration = new Declaration(request.type(), request.numero(), request.dateDeclaration(),
                request.citoyenId(), request.contenu(), DeclarationStatus.SOUMISE.name());
        declaration.setSourceSynchro(idempotencyKey == null ? DeclarationSource.OFFLINE.name() : idempotencyKey);
        declaration.setDateLimiteLegale(calculerDateLimite(declaration));
        Declaration saved = repository.save(declaration);
        publierEvenementDeclaration(saved, citoyen);
        publierAudit(saved, DeclarationAuditAction.SYNCHRONISATION.name());
        publierNotification(citoyen, saved, "Declaration synchronisee");
        return new DeclarationSyncResult(toDTO(saved), true);
    }

    @Override
    @Transactional
    public void traiterActeSigne(Long declarationId, String acteId) {
        Declaration declaration = repository.findById(declarationId)
                .orElseThrow(() -> new AppException(DeclarationErrorCode.NOT_FOUND, declarationId));
        declaration.setStatut(DeclarationStatus.SIGNEE.name());
        declaration.setActeId(acteId);
        repository.save(declaration);
    }

    @Override
    @Transactional
    public void traiterEvenementActeSigne(BusinessEvent event) {
        if (!EventTypes.ACTE_SIGNE.equals(event.eventType()) || event.payload().get("declarationId") == null) return;
        Long declarationId = Long.valueOf(event.payload().get("declarationId").toString());
        Object acteId = event.payload().get("acteId");
        if (acteId == null || acteId.toString().isBlank()) {
            throw new IllegalArgumentException("ACTE_SIGNE event is missing acteId");
        }
        traiterActeSigne(declarationId, acteId.toString());
    }

    private DeclarationDTO transition(Long id, DeclarationStatus status, String motif) {
        Declaration declaration = repository.findById(id)
                .orElseThrow(() -> new AppException(DeclarationErrorCode.NOT_FOUND, id));
        declaration.setStatut(status.name());
        declaration.setMotifRejet(motif);
        if (declaration.getDateLimiteLegale() == null) {
            declaration.setDateLimiteLegale(calculerDateLimite(declaration));
        }
        Declaration updated = repository.save(declaration);
        publierAudit(updated, status.name());
        return toDTO(updated);
    }

    private void publierEvenementDeclaration(Declaration declaration, CitoyenClient.CitoyenView citoyen) {
        DeclarationType type = typeConnu(declaration.getType());
        if (type == null) return;
        String eventType = switch (type) {
            case NAISSANCE -> EventTypes.NAISSANCE_DECLAREE;
            case DECES -> EventTypes.DECES_DECLARE;
            case MARIAGE -> EventTypes.MARIAGE_DECLARE;
        };
        if (eventType != null) {
            outboxWriter.enqueueEvent("declaration-service", eventType, EventPayload.of(
                    "declarationId", declaration.getId(), "type", declaration.getType(),
                    "numero", declaration.getNumero(), "dateDeclaration", declaration.getDateDeclaration(),
                    "citoyenId", declaration.getCitoyenId(), "statut", declaration.getStatut(),
                    "citoyen", EventPayload.of("nom", citoyen.nom(), "prenoms", citoyen.prenoms(),
                            "dateNaissance", citoyen.dateNaissance(), "lieuNaissance", citoyen.lieuNaissance())));
        }
    }

    private DeclarationType typeConnu(String type) {
        try {
            return DeclarationType.valueOf(type.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            return null;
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
            throw new AppException(DeclarationErrorCode.TYPE_INACTIVE);
        }
    }

    private void publierNotification(CitoyenClient.CitoyenView citoyen, Declaration declaration, String sujet) {
        Map<String, Object> payload = EventPayload.of("destinataire", citoyen.prenoms() + " " + citoyen.nom(),
                "citoyenId", citoyen.id(), "email", citoyen.email(), "telephone", citoyen.telephone(),
                "sujet", sujet, "contenu", "Votre declaration " + declaration.getNumero() + " est enregistree.");
        if (citoyen.telephone() != null && !citoyen.telephone().isBlank()) {
            outboxWriter.enqueueCommand("declaration-service", "notification.sms.send", "notifications.sms", payload);
        }
        if (citoyen.email() != null && !citoyen.email().isBlank()) {
            outboxWriter.enqueueCommand("declaration-service", "notification.email.send", "notifications.email", payload);
        }
    }

    private void publierAudit(Declaration declaration, String action) {
        outboxWriter.enqueueEvent("declaration-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Declaration", "aggregateId", declaration.getId(), "action", action,
                "citoyenId", declaration.getCitoyenId(), "type", declaration.getType(),
                "numero", declaration.getNumero()));
    }

    private LocalDate calculerDateLimite(Declaration declaration) {
        return typeConnu(declaration.getType()) == DeclarationType.NAISSANCE
                ? declaration.getDateDeclaration().plusDays(90) : null;
    }

    private DeclarationDTO toDTO(Declaration declaration) {
        return new DeclarationDTO(declaration.getId(), declaration.getType(), declaration.getNumero(),
                declaration.getDateDeclaration(), declaration.getCitoyenId(), declaration.getContenu(),
                declaration.getStatut(), declaration.getActeId(), declaration.getCreatedAt(), declaration.getUpdatedAt());
    }
}
