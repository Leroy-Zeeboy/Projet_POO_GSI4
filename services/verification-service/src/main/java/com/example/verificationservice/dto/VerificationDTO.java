package com.example.verificationservice.dto;

import java.time.LocalDateTime;

public class VerificationDTO {

    private Long id;
    private String typeObjet;
    private String idObjet;
    private LocalDateTime dateVerification;
    private String resultat;
    private String commentaire;
    private LocalDateTime createdAt;

    public VerificationDTO() {}

    public VerificationDTO(Long id, String typeObjet, String idObjet, LocalDateTime dateVerification,
                           String resultat, String commentaire, LocalDateTime createdAt) {
        this.id = id;
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.dateVerification = dateVerification;
        this.resultat = resultat;
        this.commentaire = commentaire;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTypeObjet() { return typeObjet; }
    public void setTypeObjet(String typeObjet) { this.typeObjet = typeObjet; }

    public String getIdObjet() { return idObjet; }
    public void setIdObjet(String idObjet) { this.idObjet = idObjet; }

    public LocalDateTime getDateVerification() { return dateVerification; }
    public void setDateVerification(LocalDateTime dateVerification) { this.dateVerification = dateVerification; }

    public String getResultat() { return resultat; }
    public void setResultat(String resultat) { this.resultat = resultat; }

    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}