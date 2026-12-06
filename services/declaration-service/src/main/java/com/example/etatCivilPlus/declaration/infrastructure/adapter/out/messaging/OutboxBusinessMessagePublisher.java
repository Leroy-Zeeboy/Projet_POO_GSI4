package com.example.etatCivilPlus.declaration.infrastructure.adapter.out.messaging;

import com.example.etatCivilPlus.declaration.application.port.out.BusinessMessagePublisher;
import com.example.etatCivilPlus.events.outbox.OutboxWriter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OutboxBusinessMessagePublisher implements BusinessMessagePublisher {
    private final OutboxWriter outboxWriter;

    public OutboxBusinessMessagePublisher(OutboxWriter outboxWriter) {
        this.outboxWriter = outboxWriter;
    }

    @Override
    public void publishEvent(String producer, String eventType, Map<String, Object> payload) {
        outboxWriter.enqueueEvent(producer, eventType, payload);
    }

    @Override
    public void publishCommand(String producer, String commandType, String queue, Map<String, Object> payload) {
        outboxWriter.enqueueCommand(producer, commandType, queue, payload);
    }
}
