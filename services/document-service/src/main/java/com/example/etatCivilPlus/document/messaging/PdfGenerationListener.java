package com.example.etatCivilPlus.document.messaging;

import com.example.etatCivilPlus.document.enums.DocumentCommandType;
import com.example.etatCivilPlus.document.services.interfaces.DocumentService;
import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PdfGenerationListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final DocumentService documentService;

    public PdfGenerationListener(ObjectMapper objectMapper, EventInbox eventInbox, DocumentService documentService) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.documentService = documentService;
    }

    @RabbitListener(queues = "generation.pdf")
    @Transactional
    public void generate(String json) {
        BusinessCommand command = readCommand(json);
        command.requireSupportedVersion(1);
        if (!DocumentCommandType.PDF_GENERATE.commandName().equals(command.commandType())) {
            throw new IllegalArgumentException("Unsupported PDF command: " + command.commandType());
        }
        if (!eventInbox.claim("document-service", command)) return;
        documentService.traiterCommandeGeneration(command);
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid PDF command JSON", exception);
        }
    }
}
