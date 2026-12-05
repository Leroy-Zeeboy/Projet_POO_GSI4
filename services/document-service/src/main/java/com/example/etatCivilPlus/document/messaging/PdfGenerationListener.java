package com.example.etatCivilPlus.document.messaging;

import com.example.etatCivilPlus.document.model.Document;
import com.example.etatCivilPlus.document.repository.DocumentRepository;
import com.example.etatCivilPlus.document.service.QrCodeService;
import com.example.etatCivilPlus.document.storage.MinioObjectStorage;
import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.EventPayload;
import com.example.etatCivilPlus.events.EventTypes;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

@Component
public class PdfGenerationListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final DocumentRepository documentRepository;
    private final QrCodeService qrCodeService;
    private final MinioObjectStorage objectStorage;
    private final OutboxWriter outboxWriter;

    public PdfGenerationListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                 DocumentRepository documentRepository, QrCodeService qrCodeService,
                                 MinioObjectStorage objectStorage, OutboxWriter outboxWriter) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.documentRepository = documentRepository;
        this.qrCodeService = qrCodeService;
        this.objectStorage = objectStorage;
        this.outboxWriter = outboxWriter;
    }

    @RabbitListener(queues = "generation.pdf")
    @Transactional
    public void generate(String json) {
        BusinessCommand command = readCommand(json);
        command.requireSupportedVersion(1);
        if (!"document.pdf.generate".equals(command.commandType())) {
            throw new IllegalArgumentException("Unsupported PDF command: " + command.commandType());
        }
        if (!eventInbox.claim("document-service", command)) {
            return;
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
            document = new Document(
                    "COPIE_" + type,
                    "DOC-" + command.commandId(),
                    LocalDate.parse(date.substring(0, 10)),
                    citoyenId,
                    objectName,
                    (long) pdf.length,
                    "application/pdf"
            );
        } else {
            document = documentRepository.findById(Long.valueOf(documentId.toString()))
                    .orElseThrow(() -> new IllegalStateException(
                            "No document found for PDF generation command: " + documentId));
            document.setCheminFichier(objectName);
            document.setTaille((long) pdf.length);
            document.setMimeType("application/pdf");
        }
        Object acteId = payload.get("acteId");
        if (acteId != null) {
            document.setActeId(acteId.toString());
        }
        Document saved = documentRepository.save(document);
        outboxWriter.enqueueEvent("document-service", EventTypes.DOCUMENT_GENERE, EventPayload.of(
                "documentId", saved.getId(),
                "demandeId", payload.get("demandeId"),
                "acteId", payload.get("acteId"),
                "numero", saved.getNumero(),
                "cheminFichier", saved.getCheminFichier(),
                "taille", saved.getTaille(),
                "mimeType", saved.getMimeType()
        ));
        outboxWriter.enqueueEvent("document-service", EventTypes.AUDIT_EVENEMENT, EventPayload.of(
                "aggregateType", "Document",
                "aggregateId", saved.getId(),
                "action", "GENERATION_PDF",
                "cheminFichier", saved.getCheminFichier()
        ));
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid PDF command JSON", exception);
        }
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
