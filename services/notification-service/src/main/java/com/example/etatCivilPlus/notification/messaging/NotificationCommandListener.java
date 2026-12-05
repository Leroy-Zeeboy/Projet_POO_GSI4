package com.example.etatCivilPlus.notification.messaging;

import com.example.etatCivilPlus.events.BusinessCommand;
import com.example.etatCivilPlus.events.outbox.EventInbox;
import com.example.etatCivilPlus.notification.model.Notification;
import com.example.etatCivilPlus.notification.repository.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
public class NotificationCommandListener {
    private final ObjectMapper objectMapper;
    private final EventInbox eventInbox;
    private final NotificationRepository notificationRepository;
    private final NotificationDeliveryGateway deliveryGateway;

    public NotificationCommandListener(ObjectMapper objectMapper, EventInbox eventInbox,
                                       NotificationRepository notificationRepository,
                                       NotificationDeliveryGateway deliveryGateway) {
        this.objectMapper = objectMapper;
        this.eventInbox = eventInbox;
        this.notificationRepository = notificationRepository;
        this.deliveryGateway = deliveryGateway;
    }

    @RabbitListener(queues = {"notifications.sms", "notifications.email"})
    @Transactional
    public void deliver(String json) {
        BusinessCommand command = readCommand(json);
        command.requireSupportedVersion(1);
        if (!eventInbox.claim("notification-service", command)) {
            return;
        }
        Map<String, Object> payload = command.payload();
        String channel = "notification.sms.send".equals(command.commandType()) ? "SMS"
                : "notification.email.send".equals(command.commandType()) ? "EMAIL" : null;
        if (channel == null) {
            throw new IllegalArgumentException("Unsupported notification command: " + command.commandType());
        }
        String content = required(payload, "contenu");
        String subject = optional(payload, "sujet", "Notification d'etat civil");
        String recipient = optional(payload, "destinataire", required(payload, "citoyenId"));
        String email = optional(payload, "email", null);
        String telephone = optional(payload, "telephone", null);
        if ("SMS".equals(channel) && (telephone == null || telephone.isBlank())) {
            throw new IllegalArgumentException("SMS command is missing telephone");
        }
        if ("EMAIL".equals(channel) && (email == null || email.isBlank())) {
            throw new IllegalArgumentException("Email command is missing email");
        }

        Notification notification = new Notification(
                recipient, email, subject, content, channel, "EN_COURS");
        notification.setTelephone(telephone);
        notification.setTentatives(1);
        if ("SMS".equals(channel)) {
            deliveryGateway.sendSms(telephone, content, command.commandId().toString());
        } else {
            deliveryGateway.sendEmail(email, subject, content);
        }
        notification.setStatut("ENVOYEE");
        notificationRepository.save(notification);
    }

    private BusinessCommand readCommand(String json) {
        try {
            return objectMapper.readValue(json, BusinessCommand.class);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid notification command JSON", exception);
        }
    }

    private String required(Map<String, Object> payload, String field) {
        Object value = payload.get(field);
        if (!(value instanceof String string) || string.isBlank()) {
            throw new IllegalArgumentException("Notification command is missing " + field);
        }
        return string;
    }

    private String optional(Map<String, Object> payload, String field, String defaultValue) {
        Object value = payload.get(field);
        return value == null ? defaultValue : value.toString();
    }
}
