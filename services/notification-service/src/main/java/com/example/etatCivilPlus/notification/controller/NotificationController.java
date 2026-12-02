package com.example.etatCivilPlus.notification.controller;

import com.example.etatCivilPlus.notification.dto.NotificationDTO;
import com.example.etatCivilPlus.notification.dto.NotificationRequest;
import com.example.etatCivilPlus.notification.model.Notification;
import com.example.etatCivilPlus.notification.repository.NotificationRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("notification-service - Gestion des notifications");
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> findAll() {
        List<NotificationDTO> notifications = notificationRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> findById(@PathVariable Long id) {
        return notificationRepository.findById(id)
                .map(this::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/destinataire/{destinataire}")
    public ResponseEntity<List<NotificationDTO>> findByDestinataire(@PathVariable String destinataire) {
        List<NotificationDTO> notifications = notificationRepository.findByDestinataire(destinataire).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(notifications);
    }

    @PostMapping
    public ResponseEntity<NotificationDTO> create(@Valid @RequestBody NotificationRequest request) {
        Notification notification = new Notification(
                request.getDestinataire(),
                request.getEmail(),
                request.getSujet(),
                request.getContenu(),
                request.getType(),
                request.getStatut() != null ? request.getStatut() : "EN_ATTENTE"
        );
        Notification saved = notificationRepository.save(notification);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationDTO> update(@PathVariable Long id, @Valid @RequestBody NotificationRequest request) {
        return notificationRepository.findById(id)
                .map(notification -> {
                    notification.setDestinataire(request.getDestinataire());
                    notification.setEmail(request.getEmail());
                    notification.setSujet(request.getSujet());
                    notification.setContenu(request.getContenu());
                    notification.setType(request.getType());
                    notification.setStatut(request.getStatut());
                    Notification updated = notificationRepository.save(notification);
                    return ResponseEntity.ok(toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (notificationRepository.existsById(id)) {
            notificationRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private NotificationDTO toDTO(Notification notification) {
        return new NotificationDTO(
                notification.getId(),
                notification.getDestinataire(),
                notification.getEmail(),
                notification.getSujet(),
                notification.getContenu(),
                notification.getType(),
                notification.getStatut(),
                notification.getCreatedAt()
        );
    }
}