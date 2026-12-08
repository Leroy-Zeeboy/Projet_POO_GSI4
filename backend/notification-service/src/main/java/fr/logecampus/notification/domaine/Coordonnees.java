package fr.logecampus.notification.domaine;

import java.util.Optional;

/**
 * Coordonnées d'un destinataire, lues dans l'annuaire au moment de l'envoi.
 * Usage interne uniquement : jamais exposées, jamais journalisées en clair (RG-02).
 */
public record Coordonnees(String numero, String email) {

    public Optional<String> numeroSms() {
        return Optional.ofNullable(numero).filter(n -> !n.isBlank());
    }

    public Optional<String> adresseEmail() {
        return Optional.ofNullable(email).filter(e -> !e.isBlank());
    }

    @Override
    public String toString() {
        return "Coordonnees[numero=" + Masquage.numero(numero) + ", email=" + Masquage.email(email) + "]";
    }
}
