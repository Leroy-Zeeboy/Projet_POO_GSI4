package com.example.etatCivilPlus.acte.services.implementation;

import com.example.etatCivilPlus.acte.dto.ActeDTO;
import com.example.etatCivilPlus.acte.dto.ActeRequest;
import com.example.etatCivilPlus.acte.dto.MentionRequest;
import com.example.etatCivilPlus.acte.enums.ActeErrorCode;
import com.example.etatCivilPlus.acte.enums.AuditAction;
import com.example.etatCivilPlus.acte.enums.StatutValiditeActe;
import com.example.etatCivilPlus.acte.model.Acte;
import com.example.etatCivilPlus.acte.model.ActeMention;
import com.example.etatCivilPlus.acte.repository.ActeMentionRepository;
import com.example.etatCivilPlus.acte.repository.ActeRepository;
import com.example.etatCivilPlus.acte.services.interfaces.ActeService;
import com.example.etatCivilPlus.clients.CitoyenClient;
import com.example.etatCivilPlus.clients.DeclarationClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.clients.ReferentielClient;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.exceptions.AppException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ActeServiceImpl implements ActeService {

    private final ActeRepository acteRepository;
    private final ActeMentionRepository mentionRepository;
    private final OutboxWriter outboxWriter;
    private final CitoyenClient citoyenClient;
    private final DeclarationClient declarationClient;
    private final ReferentielClient referentielClient;

    public ActeServiceImpl(ActeRepository acteRepository,
                           ActeMentionRepository mentionRepository,
                           OutboxWriter outboxWriter,
                           CitoyenClient citoyenClient,
                           DeclarationClient declarationClient,
                           ReferentielClient referentielClient) {
        this.acteRepository = acteRepository;
        this.mentionRepository = mentionRepository;
        this.outboxWriter = outboxWriter;
        this.citoyenClient = citoyenClient;
        this.declarationClient = declarationClient;
        this.referentielClient = referentielClient;
    }

    @Override
    public List<ActeDTO> findAll() {
        return acteRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public ActeDTO findById(Long id) {
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
        return toDTO(acte);
    }

    @Override
    public List<ActeDTO> findByCitoyenId(String citoyenId) {
        return acteRepository.findByCitoyenId(citoyenId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public ActeDTO create(ActeRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeActe(request.type());
        if (request.declarationId() != null) {
            verifierDeclaration(request.declarationId(), request.citoyenId());
        }
        if (acteRepository.existsByNumero(request.numero())) {
            throw new AppException(ActeErrorCode.ACTE_NUMBER_ALREADY_EXISTS);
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
        publierAudit(saved, AuditAction.CREATION.name());
        publierNotification(citoyen, saved, "Nouvel acte cree");
        return toDTO(saved);
    }

    @Override
    @Transactional
    public ActeDTO update(Long id, ActeRequest request) {
        CitoyenClient.CitoyenView citoyen = chargerCitoyen(request.citoyenId());
        verifierTypeActe(request.type());
        if (request.declarationId() != null) {
            verifierDeclaration(request.declarationId(), request.citoyenId());
        }
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
        if (acte.isImmuable()) {
            throw new AppException(ActeErrorCode.ACTE_IMMUTABLE_FOR_UPDATE);
        }
        acte.setType(request.type());
        acte.setNumero(request.numero());
        acte.setDate(request.date());
        acte.setCitoyenId(request.citoyenId());
        acte.setContenu(request.contenu());
        acte.setDeclarationId(request.declarationId());
        Acte updated = acteRepository.save(acte);
        publierAudit(updated, AuditAction.MODIFICATION.name());
        publierNotification(citoyen, updated, "Acte mis a jour");
        return toDTO(updated);
    }
    @Override
    @Transactional
    public void delete(Long id) {
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
        if (acte.isImmuable()) {
            throw new AppException(ActeErrorCode.ACTE_CANNOT_DELETE_IMMUTABLE);
        }
        publierAudit(acte, AuditAction.SUPPRESSION.name());
        acteRepository.delete(acte);
    }

    @Override
    @Transactional
    public ActeDTO signer(Long id, Map<String, String> body) {
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
        if (acte.isImmuable()) {
            throw new AppException(ActeErrorCode.ACTE_ALREADY_SIGNED);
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
        acte.setDateSignature(LocalDateTime.now());
        acte.setOfficierSignataireId(body == null ? null : body.get("officierSignataireId"));
        acte.setQrCodeUrl("/api/verifications/" + numeroNational);
        acte.setStatutValidite(StatutValiditeActe.ACTIF.name());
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
        publierAudit(signed, AuditAction.SIGNATURE.name());
        publierNotification(citoyen, signed, "Votre acte a ete signe");
        outboxWriter.enqueueCommand("acte-service", "document.pdf.generate", "generation.pdf",
                EventPayload.of("acteId", signed.getId(), "numeroNational", signed.getNumeroNational(),
                        "numeroActe", signed.getNumero(), "typeActe", signed.getType(),
                        "citoyenId", signed.getCitoyenId(), "declarationId", signed.getDeclarationId(),
                        "dateActe", signed.getDate()));
        return toDTO(signed);
    }


    @Override
    @Transactional
    public ActeDTO revoquer(Long id) {
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
        if (!acte.isImmuable()) {
            throw new AppException(ActeErrorCode.ACTE_NOT_SIGNED);
        }
        acte.setStatutValidite(StatutValiditeActe.REVOQUE.name());
        Acte revoked = acteRepository.saveAndFlush(acte);
        outboxWriter.enqueueEvent("acte-service", EventTypes.ACTE_REVOQUE, EventPayload.of(
                "acteId", revoked.getId(),
                "numeroNational", revoked.getNumeroNational(),
                "citoyenId", revoked.getCitoyenId(),
                "statutValidite", revoked.getStatutValidite()
        ));
        publierAudit(revoked, AuditAction.REVOCATION.name());
        return toDTO(revoked);
    }

    @Override
    @Transactional
    public Map<String, Object> ajouterMention(Long id, MentionRequest request) {
        Acte acte = acteRepository.findById(id)
                .orElseThrow(() -> new AppException(ActeErrorCode.ACTE_NOT_FOUND, id));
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
        publierAudit(acte, AuditAction.MENTION_AJOUTEE.name());
        return payload;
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
            throw new AppException(ActeErrorCode.ACT_TYPE_INACTIVE);
        }
    }

    private void verifierDeclaration(String declarationId, String citoyenId) {
        long id;
        try {
            id = Long.parseLong(declarationId);
        } catch (NumberFormatException exception) {
            throw new AppException(ActeErrorCode.DECLARATION_ID_INVALID, exception);
        }
        DeclarationClient.DeclarationView declaration =
                InterserviceCalls.call("declaration-service", () -> declarationClient.getById(id));
        if (!"PRETE_A_SIGNER".equals(declaration.statut())) {
            throw new AppException(ActeErrorCode.DECLARATION_NOT_READY);
        }
        if (!citoyenId.equals(declaration.citoyenId())) {
            throw new AppException(ActeErrorCode.DECLARATION_CITIZEN_MISMATCH);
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
            outboxWriter.enqueueCommand("acte-service", "document.pdf.generate".replace("document.pdf.generate", "notification.email.send"), "notifications.email", payload);
        }
    }
}
