package com.example.etatCivilPlus.notification.domain.model;

import com.example.etatCivilPlus.notification.enums.NotificationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le destinataire est obligatoire")
    @Column(nullable = false)
    private String destinataire;

    @Email
    @Column(length = 100)
    private String email;

    @Column(length = 30)
    private String telephone;

    @NotBlank(message = "Le sujet est obligatoire")
    @Column(nullable = false)
    private String sujet;

    @Column(length = 4000)
    private String contenu;

    @NotBlank(message = "Le type est obligatoire")
    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String statut = NotificationStatus.EN_ATTENTE.name();

    @Column(name = "tentatives", nullable = false)
    private int tentatives;

    @Column(name = "derniere_erreur", length = 1000)
    private String derniereErreur;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Notification() {}

    public Notification(String destinataire, String email, String sujet, String contenu,
                        String type, String statut) {
        this.destinataire = destinataire;
        this.email = email;
        this.sujet = sujet;
        this.contenu = contenu;
        this.type = type;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDestinataire() { return destinataire; }
    public void setDestinataire(String destinataire) { this.destinataire = destinataire; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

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

    public int getTentatives() { return tentatives; }
    public void setTentatives(int tentatives) { this.tentatives = tentatives; }
    public String getDerniereErreur() { return derniereErreur; }
    public void setDerniereErreur(String derniereErreur) { this.derniereErreur = derniereErreur; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}