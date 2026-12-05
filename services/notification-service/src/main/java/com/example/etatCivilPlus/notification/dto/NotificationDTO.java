package com.example.etatCivilPlus.notification.dto;

import java.time.LocalDateTime;

public record NotificationDTO(
        Long id,
        String destinataire,
        String email,
        String sujet,
        String contenu,
        String type,
        String statut,
        LocalDateTime createdAt
) {}