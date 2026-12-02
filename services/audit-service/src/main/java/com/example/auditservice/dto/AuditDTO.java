package com.example.auditservice.dto;

import java.time.LocalDateTime;

public class AuditDTO {

    private Long id;
    private String action;
    private String entite;
    private String idEntite;
    private LocalDateTime dateAction;
    private String utilisateur;
    private String details;
    private LocalDateTime createdAt;

    public AuditDTO() {}

    public AuditDTO(Long id, String action, String entite, String idEntite, LocalDateTime dateAction,
                    String utilisateur, String details, LocalDateTime createdAt) {
        this.id = id;
        this.action = action;
        this.entite = entite;
        this.idEntite = idEntite;
        this.dateAction = dateAction;
        this.utilisateur = utilisateur;
        this.details = details;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntite() { return entite; }
    public void setEntite(String entite) { this.entite = entite; }

    public String getIdEntite() { return idEntite; }
    public void setIdEntite(String idEntite) { this.idEntite = idEntite; }

    public LocalDateTime getDateAction() { return dateAction; }
    public void setDateAction(LocalDateTime dateAction) { this.dateAction = dateAction; }

    public String getUtilisateur() { return utilisateur; }
    public void setUtilisateur(String utilisateur) { this.utilisateur = utilisateur; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}