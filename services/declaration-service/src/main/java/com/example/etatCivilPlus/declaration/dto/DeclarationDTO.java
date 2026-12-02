package com.example.etatCivilPlus.declaration.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DeclarationDTO {

    private Long id;
    private String type;
    private String numero;
    private LocalDate dateDeclaration;
    private String citoyenId;
    private String contenu;
    private String statut;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public DeclarationDTO() {}

    public DeclarationDTO(Long id, String type, String numero, LocalDate dateDeclaration,
                          String citoyenId, String contenu, String statut,
                          LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.type = type;
        this.numero = numero;
        this.dateDeclaration = dateDeclaration;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
        this.statut = statut;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDate dateDeclaration) { this.dateDeclaration = dateDeclaration; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}