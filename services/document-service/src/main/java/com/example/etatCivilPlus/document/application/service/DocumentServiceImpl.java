package com.example.etatCivilPlus.document.application.service;

import com.example.etatCivilPlus.document.application.port.in.DocumentGenerationRequest;
import com.example.etatCivilPlus.document.application.port.in.DocumentService;
import com.example.etatCivilPlus.document.application.port.in.ProcessDocumentGeneration;
import com.example.etatCivilPlus.document.application.port.out.ActLookup;
import com.example.etatCivilPlus.document.application.port.out.BusinessMessagePublisher;
import com.example.etatCivilPlus.document.application.port.out.DocumentStore;
import com.example.etatCivilPlus.document.application.port.out.ObjectStorage;
import com.example.etatCivilPlus.document.application.port.out.PdfGenerator;
import com.example.etatCivilPlus.document.application.port.out.QrCodeGenerator;
import com.example.etatCivilPlus.document.domain.model.Document;
import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.document.enums.DocumentAuditAction;
import com.example.etatCivilPlus.document.enums.DocumentCommandType;
import com.example.etatCivilPlus.document.enums.DocumentErrorCode;
import com.example.etatCivilPlus.document.enums.DocumentGenerationStatus;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.exceptions.AppException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService, ProcessDocumentGeneration {
    private final DocumentStore documentStore;
    private final QrCodeGenerator qrCodeGenerator;
    private final ObjectStorage objectStorage;
    private final BusinessMessagePublisher messagePublisher;
    private final ActLookup actLookup;
    private final PdfGenerator pdfGenerator;

    public DocumentServiceImpl(
            DocumentStore documentStore,
            QrCodeGenerator qrCodeGenerator,
            ObjectStorage objectStorage,
            BusinessMessagePublisher messagePublisher,
            ActLookup actLookup,
            PdfGenerator pdfGenerator) {
        this.documentStore = documentStore;
        this.qrCodeGenerator = qrCodeGenerator;
        this.objectStorage = objectStorage;
        this.messagePublisher = messagePublisher;
        this.actLookup = actLookup;
        this.pdfGenerator = pdfGenerator;
    }

    @Override
    public List<DocumentDTO> findAll() {
        return documentStore.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public DocumentDTO findById(Long id) {
        return toDTO(findDocument(id));
    }

    @Override
    public List<DocumentDTO> findByCitoyenId(String citoyenId) {
        return documentStore.findByCitoyenId(citoyenId).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public DocumentDTO create(DocumentRequest request) {
        if (request.acteId() != null) {
            verifyAct(request.acteId(), request.citoyenId());
        }
        if (documentStore.existsByNumero(request.numero())) {
            throw new AppException(DocumentErrorCode.NUMBER_ALREADY_EXISTS);
        }

        Document document = new Document(request.type(), request.numero(), request.date(), request.citoyenId(),
                request.cheminFichier(), request.taille(), request.mimeType());
        document.setActeId(request.acteId());
        return toDTO(documentStore.save(document));
    }

    @Override
    @Transactional
    public DocumentDTO update(Long id, DocumentRequest request) {
        Document document = findDocument(id);
        if (request.acteId() != null) {
            verifyAct(request.acteId(), request.citoyenId());
        }

        document.setType(request.type());
        document.setNumero(request.numero());
        document.setDate(request.date());
        document.setCitoyenId(request.citoyenId());
        document.setActeId(request.acteId());
        document.setCheminFichier(request.cheminFichier());
        document.setTaille(request.taille());
        document.setMimeType(request.mimeType());
        return toDTO(documentStore.save(document));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!documentStore.existsById(id)) {
            throw new AppException(DocumentErrorCode.NOT_FOUND, id);
        }
        documentStore.deleteById(id);
    }

    @Override
    @Transactional
    public Map<String, Object> genererQr(Long id) {
        Document document = findDocument(id);
        String payload = "etatcivil://acte/" + document.getNumero();
        String reference = "qr/" + document.getId() + ".png";
        objectStorage.store(reference, qrCodeGenerator.generate(payload), "image/png");
        document.setCheminFichier(reference);
        document.setMimeType("image/png");
        documentStore.save(document);
        return Map.of("payload", payload, "reference", reference);
    }

    @Override
    @Transactional
    public Map<String, Object> genererPdf(Long id) {
        Document document = findDocument(id);
        ActLookup.ActView act = document.getActeId() == null
                ? null : verifyAct(document.getActeId(), document.getCitoyenId());

        Map<String, Object> payload = new HashMap<>();
        payload.put("documentId", document.getId());
        payload.put("acteId", act == null ? document.getActeId() : act.id());
        payload.put("numeroNational", act == null ? null : act.numeroNational());
        payload.put("numeroActe", document.getNumero());
        payload.put("typeActe", document.getType());
        payload.put("citoyenId", document.getCitoyenId());
        payload.put("dateActe", act == null ? document.getDate() : act.date());
        messagePublisher.publishCommand("document-service", "document.pdf.generate",
                "generation.pdf", payload);
        return Map.of("documentId", id, "statut", DocumentGenerationStatus.EN_ATTENTE.name());
    }

    @Override
    @Transactional
    public void traiterCommandeGeneration(DocumentGenerationRequest command) {
        if (!DocumentCommandType.PDF_GENERATE.commandName().equals(command.commandType())) {
            throw new IllegalArgumentException("Unsupported PDF command: " + command.commandType());
        }

        Map<String, Object> payload = command.payload();
        String numero = string(payload, "numeroNational",
                string(payload, "numeroActe", command.commandId().toString()));
        String type = string(payload, "typeCopie", string(payload, "typeActe", "ACTE"));
        String citoyenId = string(payload, "citoyenId", "INCONNU");
        String date = string(payload, "dateActe", LocalDate.now().toString());
        String qrPayload = "etatcivil://acte/" + numero;
        byte[] pdf = pdfGenerator.generate(type, numero, citoyenId, date, qrCodeGenerator.generate(qrPayload));
        String objectName = "generated/" + command.commandId() + ".pdf";
        objectStorage.store(objectName, pdf, "application/pdf");

        Document document;
        Object documentId = payload.get("documentId");
        if (documentId == null) {
            document = new Document("COPIE_" + type, "DOC-" + command.commandId(),
                    LocalDate.parse(date.substring(0, 10)), citoyenId, objectName,
                    (long) pdf.length, "application/pdf");
        } else {
            document = findDocument(Long.valueOf(documentId.toString()));
            document.setCheminFichier(objectName);
            document.setTaille((long) pdf.length);
            document.setMimeType("application/pdf");
        }

        Object acteId = payload.get("acteId");
        if (acteId != null) {
            document.setActeId(acteId.toString());
        }
        Document saved = documentStore.save(document);

        Map<String, Object> generatedPayload = new HashMap<>();
        generatedPayload.put("documentId", saved.getId());
        generatedPayload.put("demandeId", payload.get("demandeId"));
        generatedPayload.put("acteId", payload.get("acteId"));
        generatedPayload.put("numero", saved.getNumero());
        generatedPayload.put("cheminFichier", saved.getCheminFichier());
        generatedPayload.put("taille", saved.getTaille());
        generatedPayload.put("mimeType", saved.getMimeType());
        messagePublisher.publishEvent("document-service", EventTypes.DOCUMENT_GENERE, generatedPayload);

        Map<String, Object> auditPayload = new HashMap<>();
        auditPayload.put("aggregateType", "Document");
        auditPayload.put("aggregateId", saved.getId());
        auditPayload.put("action", DocumentAuditAction.GENERATION_PDF.name());
        auditPayload.put("cheminFichier", saved.getCheminFichier());
        messagePublisher.publishEvent("document-service", EventTypes.AUDIT_EVENEMENT, auditPayload);
    }

    private Document findDocument(Long id) {
        return documentStore.findById(id)
                .orElseThrow(() -> new AppException(DocumentErrorCode.NOT_FOUND, id));
    }

    private DocumentDTO toDTO(Document document) {
        return new DocumentDTO(document.getId(), document.getType(), document.getNumero(), document.getDate(),
                document.getCitoyenId(), document.getActeId(), document.getCheminFichier(), document.getTaille(),
                document.getMimeType(), document.getCreatedAt(), document.getUpdatedAt());
    }

    private ActLookup.ActView verifyAct(String acteId, String citoyenId) {
        ActLookup.ActView act = actLookup.findById(acteId);
        if (!citoyenId.equals(act.citoyenId())) {
            throw new AppException(DocumentErrorCode.ACT_CITIZEN_MISMATCH);
        }
        if (!act.immuable() || !"ACTIF".equals(act.statutValidite())) {
            throw new AppException(DocumentErrorCode.ACT_NOT_ACTIVE);
        }
        return act;
    }

    private String string(Map<String, Object> payload, String field, String defaultValue) {
        Object value = payload.get(field);
        return value == null ? defaultValue : value.toString();
    }
}
