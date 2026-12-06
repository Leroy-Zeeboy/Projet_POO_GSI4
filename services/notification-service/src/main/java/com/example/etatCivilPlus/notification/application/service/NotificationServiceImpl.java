package com.example.etatCivilPlus.notification.application.service;

import com.example.etatCivilPlus.exceptions.AppException;
import com.example.etatCivilPlus.notification.application.port.in.NotificationDeliveryRequest;
import com.example.etatCivilPlus.notification.enums.NotificationChannel;
import com.example.etatCivilPlus.notification.enums.NotificationCommandType;
import com.example.etatCivilPlus.notification.dto.NotificationDTO;
import com.example.etatCivilPlus.notification.dto.NotificationRequest;
import com.example.etatCivilPlus.notification.enums.NotificationErrorCode;
import com.example.etatCivilPlus.notification.enums.NotificationStatus;
import com.example.etatCivilPlus.notification.domain.model.Notification;
import com.example.etatCivilPlus.notification.application.port.out.NotificationDeliveryPort;
import com.example.etatCivilPlus.notification.application.port.out.NotificationStore;
import com.example.etatCivilPlus.notification.application.port.in.NotificationService;
import com.example.etatCivilPlus.notification.application.port.in.DeliverNotification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class NotificationServiceImpl implements NotificationService, DeliverNotification {
    private static final int MAX_ATTEMPTS = 3;
    private final NotificationStore repository;
    private final NotificationDeliveryPort deliveryGateway;

    public NotificationServiceImpl(NotificationStore repository, NotificationDeliveryPort deliveryGateway) {
        this.repository = repository;
        this.deliveryGateway = deliveryGateway;
    }

    @Override public List<NotificationDTO> findAll() {
        return repository.findAll().stream().map(this::toDTO).toList();
    }

    @Override public NotificationDTO findById(Long id) {
        return toDTO(repository.findById(id)
                .orElseThrow(() -> new AppException(NotificationErrorCode.NOT_FOUND, id)));
    }

    @Override public List<NotificationDTO> findByDestinataire(String destinataire) {
        return repository.findByDestinataire(destinataire).stream().map(this::toDTO).toList();
    }

    @Override
    @Transactional
    public NotificationDTO create(NotificationRequest request) {
        Notification notification = new Notification(request.destinataire(), request.email(), request.sujet(),
                request.contenu(), request.type(),
                request.statut() == null ? NotificationStatus.EN_ATTENTE.name() : request.statut());
        return toDTO(repository.save(notification));
    }

    @Override
    @Transactional
    public NotificationDTO update(Long id, NotificationRequest request) {
        Notification notification = findEntity(id);
        notification.setDestinataire(request.destinataire());
        notification.setEmail(request.email());
        notification.setSujet(request.sujet());
        notification.setContenu(request.contenu());
        notification.setType(request.type());
        notification.setStatut(request.statut());
        return toDTO(repository.save(notification));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) throw new AppException(NotificationErrorCode.NOT_FOUND, id);
        repository.deleteById(id);
    }

    @Override
    @Transactional
    public NotificationDTO envoyer(Long id) {
        Notification notification = findEntity(id);
        notification.setTentatives(notification.getTentatives() + 1);
        notification.setStatut(NotificationStatus.ENVOYEE.name());
        notification.setDerniereErreur(null);
        return toDTO(repository.save(notification));
    }

    @Override
    @Transactional
    public NotificationDTO marquerEchec(Long id, String message) {
        Notification notification = findEntity(id);
        notification.setTentatives(notification.getTentatives() + 1);
        notification.setDerniereErreur(message);
        notification.setStatut((notification.getTentatives() >= MAX_ATTEMPTS
                ? NotificationStatus.ABANDONNEE : NotificationStatus.ECHEC).name());
        return toDTO(repository.save(notification));
    }

    @Override
    @Transactional
    public void livrer(NotificationDeliveryRequest command) {
        Map<String, Object> payload = command.payload();
        NotificationCommandType commandType = NotificationCommandType.from(command.commandType());
        NotificationChannel channel = commandType.channel();
        String contenu = required(payload, "contenu");
        String sujet = optional(payload, "sujet", "Notification d'etat civil");
        String citoyenId = required(payload, "citoyenId");
        String destinataire = optional(payload, "destinataire", citoyenId);
        String email = optional(payload, "email", null);
        String telephone = optional(payload, "telephone", null);
        if (channel == NotificationChannel.SMS && (telephone == null || telephone.isBlank())) {
            throw new IllegalArgumentException("SMS command is missing telephone");
        }
        if (channel == NotificationChannel.EMAIL && (email == null || email.isBlank())) {
            throw new IllegalArgumentException("Email command is missing email");
        }

        Notification notification = new Notification(destinataire, email, sujet, contenu, channel.name(),
                NotificationStatus.EN_COURS.name());
        notification.setTelephone(telephone);
        notification.setTentatives(1);
        if (channel == NotificationChannel.SMS) {
            deliveryGateway.sendSms(telephone, contenu, command.commandId().toString());
        } else {
            deliveryGateway.sendEmail(email, sujet, contenu);
        }
        notification.setStatut(NotificationStatus.ENVOYEE.name());
        repository.save(notification);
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

    private Notification findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AppException(NotificationErrorCode.NOT_FOUND, id));
    }

    private NotificationDTO toDTO(Notification notification) {
        return new NotificationDTO(notification.getId(), notification.getDestinataire(), notification.getEmail(),
                notification.getSujet(), notification.getContenu(), notification.getType(),
                notification.getStatut(), notification.getCreatedAt());
    }
}
