package com.example.etatCivilPlus.notification.dto;

import java.time.LocalDateTime;

public class NotificationDTO {

    private Long id;
    private String destinataire;
    private String email;
    private String sujet;
    private String contenu;
    private String type;
    private String statut;
    private LocalDateTime createdAt;

    public NotificationDTO() {}

    public NotificationDTO(Long id, String destinataire, String email, String sujet,
                           String contenu, String type, String statut, LocalDateTime createdAt) {
        this.id = id;
        this.destinataire = destinataire;
        this.email = email;
        this.sujet = sujet;
        this.contenu = contenu;
        this.type = type;
        this.statut = statut;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDestinataire() { return destinataire; }
    public void setDestinataire(String destinataire) { this.destinataire = destinataire; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSujet() { return sujet; }
    public void setSujet(String sujet) { this.sujet = sujet; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}