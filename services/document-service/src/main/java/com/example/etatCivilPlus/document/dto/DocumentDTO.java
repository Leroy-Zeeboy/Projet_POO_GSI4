package com.example.etatCivilPlus.document.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DocumentDTO {

    private Long id;
    private String type;
    private String numero;
    private LocalDate date;
    private String citoyenId;
    private String cheminFichier;
    private Long taille;
    private String mimeType;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DocumentDTO() {}

    public DocumentDTO(Long id, String type, String numero, LocalDate date, String citoyenId,
                       String cheminFichier, Long taille, String mimeType,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.cheminFichier = cheminFichier;
        this.taille = taille;
        this.mimeType = mimeType;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}