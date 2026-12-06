package com.example.etatCivilPlus.notification.messaging;

import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.notification.services.interfaces.NotificationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


@Component
public class NotificationCommandListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final NotificationService notificationService;

    public NotificationCommandListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                       NotificationService notificationService) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.notificationService = notificationService;
    }

    @RabbitListener(queues = {"notifications.sms", "notifications.email"})
    @Transactional
    public void deliver(String json) {
        BusinessCommand command = readCommand(json);
        command.requireSupportedVersion(1);
        if (!eventInbox.claim("notification-service", command)) {
            return;
        }
        notificationService.livrer(command);
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid notification command JSON", exception);
        }
    }

}
