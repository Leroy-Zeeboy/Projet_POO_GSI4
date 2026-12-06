package com.example.etatCivilPlus.document.services.implementation;

import com.example.etatCivilPlus.clients.ActeClient;
import com.example.etatCivilPlus.clients.InterserviceCalls;
import com.example.etatCivilPlus.document.dto.DocumentDTO;
import com.example.etatCivilPlus.document.dto.DocumentRequest;
import com.example.etatCivilPlus.document.enums.DocumentErrorCode;
import com.example.etatCivilPlus.document.enums.DocumentAuditAction;
import com.example.etatCivilPlus.document.enums.DocumentCommandType;
import com.example.etatCivilPlus.document.enums.DocumentGenerationStatus;
import com.example.etatCivilPlus.document.model.Document;
import com.example.etatCivilPlus.document.repository.DocumentRepository;
import com.example.etatCivilPlus.document.service.QrCodeService;
import com.example.etatCivilPlus.document.services.interfaces.DocumentService;
import com.example.etatCivilPlus.document.storage.MinioObjectStorage;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.example.etatCivilPlus.exceptions.AppException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {
    private final DocumentRepository repository;
    private final QrCodeService qrCodeService;
    private final MinioObjectStorage objectStorage;
    private final OutboxWriter outboxWriter;
    private final ActeClient acteClient;

    public DocumentServiceImpl(DocumentRepository repository, QrCodeService qrCodeService,
                               MinioObjectStorage objectStorage, OutboxWriter outboxWriter,
                               ActeClient acteClient) {
        this.repository = repository;
        this.qrCodeService = qrCodeService;
        this.objectStorage = objectStorage;
        this.outboxWriter = outboxWriter;
        this.acteClient = acteClient;
    }

    @Override public List<DocumentDTO> findAll() {
        return repository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override public DocumentDTO findById(Long id) {
        return toDTO(repository.findById(id).orElseThrow(() -> new AppException(DocumentErrorCode.NOT_FOUND, id)));
    }

    @Override public List<DocumentDTO> findByCitoyenId(String citoyenId) {
        return repository.findByCitoyenId(citoyenId).stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DocumentDTO create(DocumentRequest request) {
        if (request.acteId() != null) verifierActe(request.acteId(), request.citoyenId());
        if (repository.existsByNumero(request.numero())) {
            throw new AppException(DocumentErrorCode.NUMBER_ALREADY_EXISTS);
        }
        Document document = new Document(request.type(), request.numero(), request.date(), request.citoyenId(),
                request.cheminFichier(), request.taille(), request.mimeType());
        document.setActeId(request.acteId());
        return toDTO(repository.save(document));
    }

    @Override
    @Transactional
    public DocumentDTO update(Long id, DocumentRequest request) {
        Document document = repository.findById(id)
                .orElseThrow(() -> new AppException(DocumentErrorCode.NOT_FOUND, id));
        if (request.acteId() != null) verifierActe(request.acteId(), request.citoyenId());
        document.setType(request.type());
        document.setNumero(request.numero());
        document.setDate(request.date());
        document.setCitoyenId(request.citoyenId());
        document.setActeId(request.acteId());
        document.setCheminFichier(request.cheminFichier());
        document.setTaille(request.taille());
        document.setMimeType(request.mimeType());
        return toDTO(repository.save(document));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new AppException(DocumentErrorCode.NOT_FOUND, id);
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public Map<String, Object> genererQr(Long id) {
        Document document = repository.findById(id)
                .orElseThrow(() -> new AppException(DocumentErrorCode.NOT_FOUND, id));
        String payload = "etatcivil://acte/" + document.getNumero();
        String reference = "qr/" + document.getId() + ".png";
        objectStorage.store(reference, qrCodeService.generate(payload), "image/png");
        document.setCheminFichier(reference);
        document.setMimeType("image/png");
        repository.save(document);
        return Map.of("payload", payload, "reference", reference);
    }

    @Override
    @Transactional
    public Map<String, Object> genererPdf(Long id) {
        Document document = repository.findById(id)
                .orElseThrow(() -> new AppException(DocumentErrorCode.NOT_FOUND, id));
        ActeClient.ActeView acte = document.getActeId() == null
                ? null : verifierActe(document.getActeId(), document.getCitoyenId());
        outboxWriter.enqueueCommand("document-service", "document.pdf.generate", "generation.pdf",
                EventPayload.of("documentId", document.getId(),
                        "acteId", acte == null ? document.getActeId() : acte.id(),
                        "numeroNational", acte == null ? null : acte.numeroNational(),
                        "numeroActe", document.getNumero(), "typeActe", document.getType(),
                        "citoyenId", document.getCitoyenId(),
                        "dateActe", acte == null ? document.getDate() : acte.date()));
        return Map.of("documentId", id, "statut", DocumentGenerationStatus.EN_ATTENTE.name());
    }

    @Override
    @Transactional
    public void traiterCommandeGeneration(BusinessCommand command) {
        if (!DocumentCommandType.PDF_GENERATE.commandName().equals(command.commandType())) {
            throw new IllegalArgumentException("Unsupported PDF command: " + command.commandType());
        }
        Map<String, Object> payload = command.payload();
        String numero = string(payload, "numeroNational", string(payload, "numeroActe", command.commandId().toString()));
        String type = string(payload, "typeCopie", string(payload, "typeActe", "ACTE"));
        String citoyenId = string(payload, "citoyenId", "INCONNU");
        String date = string(payload, "dateActe", LocalDate.now().toString());
        String qrPayload = "etatcivil://acte/" + numero;
        byte[] pdf = createPdf(type, numero, citoyenId, date, qrPayload);
        String objectName = "generated/" + command.commandId() + ".pdf";
        objectStorage.store(objectName, pdf, "application/pdf");

        Document document;
        Object documentId = payload.get("documentId");
        if (documentId == null) {
            document = new Document("COPIE_" + type, "DOC-" + command.commandId(),
                    LocalDate.parse(date.substring(0, 10)), citoyenId, objectName,
                    (long) pdf.length, "application/pdf");
        } else {
            document = repository.findById(Long.valueOf(documentId.toString()))
                    .orElseThrow(() -> new IllegalStateException(
                            "No document found for PDF generation command: " + documentId));
            document.setCheminFichier(objectName);
            document.setTaille((long) pdf.length);
            document.setMimeType("application/pdf");
        }
        Object acteId = payload.get("acteId");
        if (acteId != null) document.setActeId(acteId.toString());
        Document saved = repository.save(document);
        outboxWriter.enqueueEvent("document-service", EventTypes.DOCUMENT_GENERE, EventPayload.of(
                "documentId", saved.getId(), "demandeId", payload.get("demandeId"),
                "acteId", payload.get("acteId"), "numero", saved.getNumero(),
                "cheminFichier", saved.getCheminFichier(), "taille", saved.getTaille(),
                "mimeType", saved.getMimeType()));
        outboxWriter.enqueueEvent("document-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Document", "aggregateId", saved.getId(),
                "action", DocumentAuditAction.GENERATION_PDF.name(),
                "cheminFichier", saved.getCheminFichier()));
    }

    private DocumentDTO toDTO(Document document) {
        return new DocumentDTO(document.getId(), document.getType(), document.getNumero(), document.getDate(),
                document.getCitoyenId(), document.getActeId(), document.getCheminFichier(), document.getTaille(),
                document.getMimeType(), document.getCreatedAt(), document.getUpdatedAt());
    }

    private ActeClient.ActeView verifierActe(String acteId, String citoyenId) {
        ActeClient.ActeView acte = InterserviceCalls.call("acte-service", () -> acteClient.getById(acteId));
        if (!citoyenId.equals(acte.citoyenId())) throw new AppException(DocumentErrorCode.ACT_CITIZEN_MISMATCH);
        if (!acte.immuable() || !"ACTIF".equals(acte.statutValidite())) {
            throw new AppException(DocumentErrorCode.ACT_NOT_ACTIVE);
        }
        return acte;
    }

    private byte[] createPdf(String type, String numero, String citoyenId, String date, String qrPayload) {
        try (PDDocument pdf = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            pdf.addPage(page);
            byte[] qrImage = qrCodeService.generate(qrPayload);
            PDImageXObject image = PDImageXObject.createFromByteArray(pdf, qrImage, "verification-qr");
            try (PDPageContentStream content = new PDPageContentStream(pdf, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD), 18);
                content.newLineAtOffset(60, 760);
                content.showText("ETAT CIVIL - " + printable(type));
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(0, -40);
                content.showText("Numero: " + printable(numero));
                content.newLineAtOffset(0, -24);
                content.showText("Citoyen: " + printable(citoyenId));
                content.newLineAtOffset(0, -24);
                content.showText("Date: " + printable(date));
                content.endText();
                content.drawImage(image, 380, 520, 140, 140);
            }
            pdf.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not generate PDF document", exception);
        }
    }

    private String printable(String value) {
        return java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String string(Map<String, Object> payload, String field, String defaultValue) {
        Object value = payload.get(field);
        return value == null ? defaultValue : value.toString();
    }
}
