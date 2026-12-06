package com.example.etatCivilPlus.document.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.document.enums.DocumentCommandType;
import com.example.etatCivilPlus.document.application.port.in.ProcessDocumentGeneration;
import com.example.etatCivilPlus.document.application.port.in.DocumentGenerationRequest;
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
    private final ProcessDocumentGeneration processDocumentGeneration;

    public PdfGenerationListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                 ProcessDocumentGeneration processDocumentGeneration) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.processDocumentGeneration = processDocumentGeneration;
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
        processDocumentGeneration.traiterCommandeGeneration(new DocumentGenerationRequest(
                command.commandId(), command.commandType(), command.payload()));
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid PDF command JSON", exception);
        }
    }
}
