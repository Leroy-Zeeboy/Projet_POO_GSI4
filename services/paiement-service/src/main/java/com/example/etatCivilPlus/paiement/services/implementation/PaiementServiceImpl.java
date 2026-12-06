package com.example.etatCivilPlus.paiement.services.implementation;

import com.example.etatCivilPlus.clients.ActeClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.exceptions.AppException;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieDTO;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieRequest;
import com.example.etatCivilPlus.paiement.enums.PaiementAuditAction;
import com.example.etatCivilPlus.paiement.enums.PaiementErrorCode;
import com.example.etatCivilPlus.paiement.enums.PaiementOperateur;
import com.example.etatCivilPlus.paiement.enums.PaiementStatus;
import com.example.etatCivilPlus.paiement.model.DemandeCopie;
import com.example.etatCivilPlus.paiement.repository.DemandeCopieRepository;
import com.example.etatCivilPlus.paiement.services.interfaces.PaiementService;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PaiementServiceImpl implements PaiementService {
    private final DemandeCopieRepository repository;
    private final OutboxWriter outboxWriter;
    private final ActeClient acteClient;

    public PaiementServiceImpl(DemandeCopieRepository repository, OutboxWriter outboxWriter, ActeClient acteClient) {
        this.repository = repository;
        this.outboxWriter = outboxWriter;
        this.acteClient = acteClient;
    }

    @Override public List<DemandeCopieDTO> demandes() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override public List<DemandeCopieDTO> demandesCitoyen(String citoyenId) {
        return repository.findByCitoyenId(citoyenId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public DemandeCopieDTO creer(DemandeCopieRequest request) {
        ActeClient.ActeView acte = chargerActe(request.acteId(), request.citoyenId());
        DemandeCopie demande = new DemandeCopie();
        demande.setCitoyenId(request.citoyenId());
        demande.setActeId(request.acteId());
        demande.setTypeCopie(request.typeCopie());
        demande.setModeRetrait(request.modeRetrait());
        demande.setOperateur(request.operateur() == null ? PaiementOperateur.GUICHET.name() : request.operateur());
        demande.setMontant(request.montant() == null ? BigDecimal.ZERO : request.montant());
        demande.setEmail(request.email());
        demande.setTelephone(request.telephone());
        boolean guichet = PaiementOperateur.GUICHET.name().equalsIgnoreCase(demande.getOperateur());
        demande.setStatut((guichet ? PaiementStatus.CONFIRME : PaiementStatus.EN_ATTENTE).name());
        if (guichet) demande.setDateTransaction(LocalDateTime.now());
        DemandeCopie saved = repository.save(demande);
        publierAudit(saved, PaiementAuditAction.CREATION.name());
        if (PaiementStatus.CONFIRME.name().equals(saved.getStatut())) publierConfirmation(saved, acte);
        return toDTO(saved);
    }

    @Override
    @Transactional
    public DemandeCopieDTO callback(String callbackId, Map<String, String> body) {
        if (body == null || callbackId == null || callbackId.isBlank()) {
            throw new AppException(PaiementErrorCode.CALLBACK_INVALID);
        }
        PaiementStatus status;
        try {
            status = PaiementStatus.valueOf(body.get("statut"));
        } catch (IllegalArgumentException | NullPointerException exception) {
            throw new AppException(PaiementErrorCode.CALLBACK_INVALID);
        }
        if (status != PaiementStatus.CONFIRME && status != PaiementStatus.ECHEC) {
            throw new AppException(PaiementErrorCode.CALLBACK_INVALID);
        }
        DemandeCopie existingCallback = repository.findByCallbackId(callbackId).orElse(null);
        if (existingCallback != null) return toDTO(existingCallback);

        Long demandeId;
        try {
            demandeId = Long.valueOf(body.get("demandeId"));
        } catch (NumberFormatException | NullPointerException exception) {
            throw new AppException(PaiementErrorCode.CALLBACK_INVALID);
        }
        DemandeCopie demande = repository.findById(demandeId)
                .orElseThrow(() -> new AppException(PaiementErrorCode.REQUEST_NOT_FOUND, demandeId));
        if (PaiementStatus.CONFIRME.name().equals(demande.getStatut())
                || PaiementStatus.ECHEC.name().equals(demande.getStatut())) {
            throw new AppException(PaiementErrorCode.REQUEST_FINALIZED);
        }
        demande.setCallbackId(callbackId);
        demande.setStatut(status.name());
        demande.setDateTransaction(LocalDateTime.now());
        DemandeCopie saved = repository.save(demande);
        publierAudit(saved, (status == PaiementStatus.ECHEC
                ? PaiementAuditAction.ECHEC : PaiementAuditAction.CONFIRMATION).name());
        if (status == PaiementStatus.CONFIRME) {
            publierConfirmation(saved, chargerActe(saved.getActeId(), saved.getCitoyenId()));
        }
        return toDTO(saved);
    }

    @Override
    @Transactional
    public void marquerDocumentGenere(Long demandeId) {
        DemandeCopie demande = repository.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException(
                        "No payment request found for generated document event: " + demandeId));
        demande.setStatut(PaiementStatus.DOCUMENT_GENERE.name());
        repository.save(demande);
    }

    private ActeClient.ActeView chargerActe(String acteId, String citoyenId) {
        ActeClient.ActeView acte = InterserviceCalls.call("acte-service", () -> acteClient.getById(acteId));
        if (!citoyenId.equals(acte.citoyenId())) throw new AppException(PaiementErrorCode.ACT_CITIZEN_MISMATCH);
        if (!acte.immuable() || !"ACTIF".equals(acte.statutValidite())) {
            throw new AppException(PaiementErrorCode.ACT_NOT_ACTIVE);
        }
        return acte;
    }

    private DemandeCopieDTO toDTO(DemandeCopie demande) {
        return new DemandeCopieDTO(demande.getId(), demande.getCitoyenId(), demande.getActeId(),
                demande.getTypeCopie(), demande.getModeRetrait(), demande.getOperateur(), demande.getMontant(),
                demande.getStatut(), demande.getCallbackId(), demande.getDateTransaction(), demande.getCreatedAt());
    }

    private void publierConfirmation(DemandeCopie demande, ActeClient.ActeView acte) {
        outboxWriter.enqueueEvent("paiement-service", EventTypes.PAIEMENT_CONFIRME, EventPayload.of(
                "paiementId", demande.getId(), "acteId", demande.getActeId(), "citoyenId", demande.getCitoyenId(),
                "montant", demande.getMontant(), "operateur", demande.getOperateur(),
                "callbackId", demande.getCallbackId(), "dateTransaction", demande.getDateTransaction()));
        Map<String, Object> notification = EventPayload.of("destinataire", demande.getCitoyenId(),
                "citoyenId", demande.getCitoyenId(), "email", demande.getEmail(),
                "telephone", demande.getTelephone(), "sujet", "Paiement confirme",
                "contenu", "Le paiement de la demande " + demande.getId() + " est confirme.");
        if (demande.getTelephone() != null && !demande.getTelephone().isBlank()) {
            outboxWriter.enqueueCommand("paiement-service", "notification.sms.send", "notifications.sms", notification);
        }
        if (demande.getEmail() != null && !demande.getEmail().isBlank()) {
            outboxWriter.enqueueCommand("paiement-service", "notification.email.send", "notifications.email", notification);
        }
        outboxWriter.enqueueCommand("paiement-service", "document.pdf.generate", "generation.pdf",
                EventPayload.of("demandeId", demande.getId(), "acteId", acte.id(),
                        "numeroNational", acte.numeroNational(), "numeroActe", acte.numero(),
                        "typeActe", acte.type(), "typeCopie", demande.getTypeCopie(),
                        "citoyenId", demande.getCitoyenId(), "dateActe", acte.date()));
    }

    private void publierAudit(DemandeCopie demande, String action) {
        outboxWriter.enqueueEvent("paiement-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Paiement", "aggregateId", demande.getId(), "action", action,
                "acteId", demande.getActeId(), "citoyenId", demande.getCitoyenId(),
                "montant", demande.getMontant()));
    }
}
