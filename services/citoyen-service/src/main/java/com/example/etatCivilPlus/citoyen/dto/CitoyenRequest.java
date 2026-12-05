package com.example.etatCivilPlus.citoyen.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CitoyenRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Les prénoms sont obligatoires") String prenoms,
        @NotNull(message = "La date de naissance est obligatoire") LocalDate dateNaissance,
        @NotBlank(message = "Le lieu de naissance est obligatoire") String lieuNaissance,
        @NotBlank(message = "Le sexe est obligatoire") String sexe,
        @NotBlank(message = "La nationalité est obligatoire") String nationalite,
        String adresse,
        @Email(message = "L'email doit être valide") String email,
        String telephone
) {}