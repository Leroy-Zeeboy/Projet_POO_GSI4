package com.example.etatCivilPlus.acte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class ActeDTO {

    private Long id;
    private String type;
    private String numero;
    private LocalDate date;
    private String citoyenId;
    private String contenu;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ActeDTO() {}

    public ActeDTO(Long id, String type, String numero, LocalDate date, String citoyenId,
                   String contenu, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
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

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}