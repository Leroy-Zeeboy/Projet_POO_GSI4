package com.example.etatCivilPlus.acte.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class ActeRequest {

    @NotBlank(message = "Le type d'acte est obligatoire")
    private String type;

    @NotBlank(message = "Le numéro d'acte est obligatoire")
    private String numero;

    @NotNull(message = "La date d'acte est obligatoire")
    private LocalDate date;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    private String citoyenId;

    private String contenu;

    public ActeRequest() {}

    public ActeRequest(String type, String numero, LocalDate date, String citoyenId, String contenu) {
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }
}