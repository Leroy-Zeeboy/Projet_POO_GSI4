package fr.logecampus.notification.api;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.notification.application.ServiceCentre;

/**
 * Centre de notifications et préférences de l'utilisateur connecté (E16, EF-63).
 * Chacun ne voit que ses propres notifications : l'identifiant vient du jeton, jamais de la requête.
 */
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
class NotificationController {

    private final ServiceCentre service;

    NotificationController(ServiceCentre service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    List<NotificationReponse> lister(@AuthenticationPrincipal Jwt jwt) {
        return service.lister(jwt.getSubject()).stream().map(NotificationReponse::depuis).toList();
    }

    @PostMapping("/{notificationId}/lecture")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> marquerLue(@AuthenticationPrincipal Jwt jwt, @PathVariable String notificationId) {
        return service.marquerLue(jwt.getSubject(), notificationId)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/lecture")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> toutMarquerLu(@AuthenticationPrincipal Jwt jwt) {
        service.toutMarquerLu(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/preferences")
    @PreAuthorize("isAuthenticated()")
    PreferencesDto preferences(@AuthenticationPrincipal Jwt jwt) {
        return PreferencesDto.depuis(service.preferences(jwt.getSubject()));
    }

    @PutMapping("/preferences")
    @PreAuthorize("isAuthenticated()")
    PreferencesDto modifierPreferences(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PreferencesDto dto) {
        return PreferencesDto.depuis(service.modifierPreferences(jwt.getSubject(), dto.versDomaine()));
    }

    @PostMapping("/appareils")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> enregistrerAppareil(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AppareilRequete requete) {
        service.enregistrerAppareil(jwt.getSubject(), requete.jeton());
        return ResponseEntity.noContent().build();
    }
}
