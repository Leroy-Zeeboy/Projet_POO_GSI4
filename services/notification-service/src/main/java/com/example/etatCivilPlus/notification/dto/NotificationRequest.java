package com.example.etatCivilPlus.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record NotificationRequest(
        @NotBlank(message = "Le destinataire est obligatoire") String destinataire,
        @Email(message = "L'email doit être valide") String email,
        @NotBlank(message = "Le sujet est obligatoire") String sujet,
        @NotBlank(message = "Le contenu est obligatoire") String contenu,
        @NotBlank(message = "Le type est obligatoire") String type,
        String statut
) {}