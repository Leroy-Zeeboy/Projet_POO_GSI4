package com.example.auditservice.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

public class AuditRequest {

    @NotBlank(message = "L'action est obligatoire")
    private String action;

    @NotBlank(message = "L'entité est obligatoire")
    private String entite;

    @NotBlank(message = "L'identifiant de l'entité est obligatoire")
    private String idEntite;

    private LocalDateTime dateAction;

    private String utilisateur;

    private String details;

    public AuditRequest() {}

    public AuditRequest(String action, String entite, String idEntite, LocalDateTime dateAction,
                        String utilisateur, String details) {
        this.action = action;
        this.entite = entite;
        this.idEntite = idEntite;
        this.dateAction = dateAction;
        this.utilisateur = utilisateur;
        this.details = details;
    }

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
}