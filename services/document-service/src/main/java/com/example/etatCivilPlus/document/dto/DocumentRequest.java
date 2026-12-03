package com.example.etatCivilPlus.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class DocumentRequest {

    @NotBlank(message = "Le type de document est obligatoire")
    private String type;

    @NotBlank(message = "Le numéro de document est obligatoire")
    private String numero;

    @NotNull(message = "La date du document est obligatoire")
    private LocalDate date;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    private String citoyenId;

    @NotBlank(message = "Le chemin du fichier est obligatoire")
    private String cheminFichier;

    @NotNull(message = "La taille est obligatoire")
    private Long taille;

    @NotBlank(message = "Le type MIME est obligatoire")
    private String mimeType;

    public DocumentRequest() {}

    public DocumentRequest(String type, String numero, LocalDate date, String citoyenId,
                           String cheminFichier, Long taille, String mimeType) {
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.cheminFichier = cheminFichier;
        this.taille = taille;
        this.mimeType = mimeType;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String cheminFichier) { this.cheminFichier = cheminFichier; }

    public Long getTaille() { return taille; }
    public void setTaille(Long taille) { this.taille = taille; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
}