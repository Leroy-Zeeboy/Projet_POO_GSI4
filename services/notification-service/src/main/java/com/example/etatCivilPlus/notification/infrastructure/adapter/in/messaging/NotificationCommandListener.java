package com.example.etatCivilPlus.notification.infrastructure.adapter.in.messaging;

import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.notification.application.port.in.DeliverNotification;
import com.example.etatCivilPlus.notification.application.port.in.NotificationDeliveryRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Component
public class NotificationCommandListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final DeliverNotification deliverNotification;

    public NotificationCommandListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                       DeliverNotification deliverNotification) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.deliverNotification = deliverNotification;
    }

    @RabbitListener(queues = {"notifications.sms", "notifications.email"})
    @Transactional
    public void deliver(String json) {
        BusinessCommand command = readCommand(json);
        command.requireSupportedVersion(1);
        if (!eventInbox.claim("notification-service", command)) {
            return;
        }
        deliverNotification.livrer(new NotificationDeliveryRequest(
                command.commandId(), command.commandType(), command.payload()));
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid notification command JSON", exception);
        }
    }

}
