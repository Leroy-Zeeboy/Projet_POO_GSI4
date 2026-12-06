package com.example.etatCivilPlus.paiement.application.service;

import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.exceptions.AppException;
import com.example.etatCivilPlus.paiement.application.port.in.PaiementService;
import com.example.etatCivilPlus.paiement.application.port.in.ProcessGeneratedDocument;
import com.example.etatCivilPlus.paiement.application.port.out.ActLookup;
import com.example.etatCivilPlus.paiement.application.port.out.BusinessMessagePublisher;
import com.example.etatCivilPlus.paiement.application.port.out.PaiementStore;
import com.example.etatCivilPlus.paiement.domain.model.DemandeCopie;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieDTO;
import com.example.etatCivilPlus.paiement.dto.DemandeCopieRequest;
import com.example.etatCivilPlus.paiement.enums.PaiementAuditAction;
import com.example.etatCivilPlus.paiement.enums.PaiementErrorCode;
import com.example.etatCivilPlus.paiement.enums.PaiementOperateur;
import com.example.etatCivilPlus.paiement.enums.PaiementStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class PaiementServiceImpl implements PaiementService, ProcessGeneratedDocument {
    private final PaiementStore paiementStore;
    private final BusinessMessagePublisher messagePublisher;
    private final ActLookup actLookup;

    public PaiementServiceImpl(
            PaiementStore paiementStore,
            BusinessMessagePublisher messagePublisher,
            ActLookup actLookup) {
        this.paiementStore = paiementStore;
        this.messagePublisher = messagePublisher;
        this.actLookup = actLookup;
    }

    @Override
    public List<DemandeCopieDTO> demandes() {
        return paiementStore.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public List<DemandeCopieDTO> demandesCitoyen(String citoyenId) {
        return paiementStore.findByCitoyenId(citoyenId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public DemandeCopieDTO creer(DemandeCopieRequest request) {
        ActLookup.ActView act = chargerActe(request.acteId(), request.citoyenId());
        DemandeCopie demande = new DemandeCopie();
        demande.setCitoyenId(request.citoyenId());
        demande.setActeId(request.acteId());
        demande.setTypeCopie(request.typeCopie());
        demande.setModeRetrait(request.modeRetrait());
        demande.setOperateur(request.operateur() == null
                ? PaiementOperateur.GUICHET.name() : request.operateur());
        demande.setMontant(request.montant() == null ? BigDecimal.ZERO : request.montant());
        demande.setEmail(request.email());
        demande.setTelephone(request.telephone());
        boolean guichet = PaiementOperateur.GUICHET.name().equalsIgnoreCase(demande.getOperateur());
        demande.setStatut((guichet ? PaiementStatus.CONFIRME : PaiementStatus.EN_ATTENTE).name());
        if (guichet) {
            demande.setDateTransaction(LocalDateTime.now());
        }

        DemandeCopie saved = paiementStore.save(demande);
        publierAudit(saved, PaiementAuditAction.CREATION.name());
        if (PaiementStatus.CONFIRME.name().equals(saved.getStatut())) {
            publierConfirmation(saved, act);
        }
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

        DemandeCopie existingCallback = paiementStore.findByCallbackId(callbackId).orElse(null);
        if (existingCallback != null) {
            return toDTO(existingCallback);
        }

        Long demandeId;
        try {
            demandeId = Long.valueOf(body.get("demandeId"));
        } catch (NumberFormatException | NullPointerException exception) {
            throw new AppException(PaiementErrorCode.CALLBACK_INVALID);
        }
        DemandeCopie demande = paiementStore.findById(demandeId)
                .orElseThrow(() -> new AppException(PaiementErrorCode.REQUEST_NOT_FOUND, demandeId));
        if (PaiementStatus.CONFIRME.name().equals(demande.getStatut())
                || PaiementStatus.ECHEC.name().equals(demande.getStatut())) {
            throw new AppException(PaiementErrorCode.REQUEST_FINALIZED);
        }

        demande.setCallbackId(callbackId);
        demande.setStatut(status.name());
        demande.setDateTransaction(LocalDateTime.now());
        DemandeCopie saved = paiementStore.save(demande);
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
        DemandeCopie demande = paiementStore.findById(demandeId)
                .orElseThrow(() -> new IllegalStateException(
                        "No payment request found for generated document event: " + demandeId));
        demande.setStatut(PaiementStatus.DOCUMENT_GENERE.name());
        paiementStore.save(demande);
    }

    private ActLookup.ActView chargerActe(String acteId, String citoyenId) {
        ActLookup.ActView act = actLookup.findById(acteId);
        if (!citoyenId.equals(act.citoyenId())) {
            throw new AppException(PaiementErrorCode.ACT_CITIZEN_MISMATCH);
        }
        if (!act.immuable() || !"ACTIF".equals(act.statutValidite())) {
            throw new AppException(PaiementErrorCode.ACT_NOT_ACTIVE);
        }
        return act;
    }

    private DemandeCopieDTO toDTO(DemandeCopie demande) {
        return new DemandeCopieDTO(demande.getId(), demande.getCitoyenId(), demande.getActeId(),
                demande.getTypeCopie(), demande.getModeRetrait(), demande.getOperateur(), demande.getMontant(),
                demande.getStatut(), demande.getCallbackId(), demande.getDateTransaction(), demande.getCreatedAt());
    }

    private void publierConfirmation(DemandeCopie demande, ActLookup.ActView act) {
        messagePublisher.publishEvent("paiement-service", EventTypes.PAIEMENT_CONFIRME, payload(
                "paiementId", demande.getId(),
                "acteId", demande.getActeId(),
                "citoyenId", demande.getCitoyenId(),
                "montant", demande.getMontant(),
                "operateur", demande.getOperateur(),
                "callbackId", demande.getCallbackId(),
                "dateTransaction", demande.getDateTransaction()));

        Map<String, Object> notification = payload(
                "destinataire", demande.getCitoyenId(),
                "citoyenId", demande.getCitoyenId(),
                "email", demande.getEmail(),
                "telephone", demande.getTelephone(),
                "sujet", "Paiement confirme",
                "contenu", "Le paiement de la demande " + demande.getId() + " est confirme.");
        if (demande.getTelephone() != null && !demande.getTelephone().isBlank()) {
            messagePublisher.publishCommand("paiement-service", "notification.sms.send",
                    "notifications.sms", notification);
        }
        if (demande.getEmail() != null && !demande.getEmail().isBlank()) {
            messagePublisher.publishCommand("paiement-service", "notification.email.send",
                    "notifications.email", notification);
        }
        messagePublisher.publishCommand("paiement-service", "document.pdf.generate", "generation.pdf",
                payload("demandeId", demande.getId(),
                        "acteId", act.id(),
                        "numeroNational", act.numeroNational(),
                        "numeroActe", act.numero(),
                        "typeActe", act.type(),
                        "typeCopie", demande.getTypeCopie(),
                        "citoyenId", demande.getCitoyenId(),
                        "dateActe", act.date()));
    }

    private void publierAudit(DemandeCopie demande, String action) {
        messagePublisher.publishEvent("paiement-service", EventTypes.AUDIT_EVENEMENT, payload(
                "aggregateType", "Paiement",
                "aggregateId", demande.getId(),
                "action", action,
                "acteId", demande.getActeId(),
                "citoyenId", demande.getCitoyenId(),
                "montant", demande.getMontant()));
    }

    private Map<String, Object> payload(Object... entries) {
        Map<String, Object> payload = new HashMap<>();
        for (int index = 0; index < entries.length; index += 2) {
            payload.put((String) entries[index], entries[index + 1]);
        }
        return payload;
    }
}
