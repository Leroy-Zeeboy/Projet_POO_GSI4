package com.example.etatCivilPlus.acte.dto;

import jakarta.validation.constraints.NotBlank;

public record MentionRequest(
        @NotBlank String texte,
        @NotBlank String type
) {}
