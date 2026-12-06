package com.example.etatCivilPlus.notification.infrastructure.adapter.in.rest;

import com.example.etatCivilPlus.notification.dto.NotificationDTO;
import com.example.etatCivilPlus.notification.dto.NotificationRequest;
import com.example.etatCivilPlus.notification.application.port.in.NotificationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/info")
    public ResponseEntity<String> info() {
        return ResponseEntity.ok("notification-service - Gestion des notifications");
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> findAll() {
        return ResponseEntity.ok(notificationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<NotificationDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.findById(id));
    }

    @GetMapping("/destinataire/{destinataire}")
    public ResponseEntity<List<NotificationDTO>> findByDestinataire(@PathVariable String destinataire) {
        return ResponseEntity.ok(notificationService.findByDestinataire(destinataire));
    }

    @PostMapping
    public ResponseEntity<NotificationDTO> create(@Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notificationService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NotificationDTO> update(@PathVariable Long id,
                                                   @Valid @RequestBody NotificationRequest request) {
        return ResponseEntity.ok(notificationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notificationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/envoyer")
    public ResponseEntity<NotificationDTO> envoyer(@PathVariable Long id) {
        return ResponseEntity.ok(notificationService.envoyer(id));
    }

    @PostMapping("/{id}/echec")
    public ResponseEntity<NotificationDTO> marquerEchec(@PathVariable Long id,
            @RequestBody(required = false) Map<String, String> body) {
        return ResponseEntity.ok(notificationService.marquerEchec(id, body == null ? null : body.get("message")));
    }
}
