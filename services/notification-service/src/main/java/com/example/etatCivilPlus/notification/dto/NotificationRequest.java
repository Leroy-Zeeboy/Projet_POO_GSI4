package com.example.etatCivilPlus.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class NotificationRequest {

    @NotBlank(message = "Le destinataire est obligatoire")
    private String destinataire;

    @Email(message = "L'email doit être valide")
    private String email;

    @NotBlank(message = "Le sujet est obligatoire")
    private String sujet;

    @NotBlank(message = "Le contenu est obligatoire")
    private String contenu;

    @NotBlank(message = "Le type est obligatoire")
    private String type;

    private String statut;

    public NotificationRequest() {}

    public NotificationRequest(String destinataire, String email, String sujet,
                               String contenu, String type, String statut) {
        this.destinataire = destinataire;
        this.email = email;
        this.sujet = sujet;
        this.contenu = contenu;
        this.type = type;
        this.statut = statut;
    }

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
}