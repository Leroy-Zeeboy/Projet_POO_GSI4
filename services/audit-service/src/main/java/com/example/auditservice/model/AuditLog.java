package com.example.auditservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "L'action est obligatoire")
    @Column(nullable = false)
    private String action;

    @NotBlank(message = "L'entité est obligatoire")
    @Column(nullable = false)
    private String entite;

    @NotBlank(message = "L'identifiant de l'entité est obligatoire")
    @Column(nullable = false)
    private String idEntite;

    @Column(nullable = false)
    private LocalDateTime dateAction;

    @Column(length = 100)
    private String utilisateur;

    @Column(length = 2000)
    private String details;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public AuditLog() {}

    public AuditLog(String action, String entite, String idEntite, LocalDateTime dateAction,
                    String utilisateur, String details) {
        this.action = action;
        this.entite = entite;
        this.idEntite = idEntite;
        this.dateAction = dateAction;
        this.utilisateur = utilisateur;
        this.details = details;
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

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}