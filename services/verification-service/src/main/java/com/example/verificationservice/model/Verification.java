package com.example.verificationservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "verifications")
public class Verification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le type d'objet est obligatoire")
    @Column(nullable = false)
    private String typeObjet;

    @NotBlank(message = "L'identifiant de l'objet est obligatoire")
    @Column(nullable = false)
    private String idObjet;

    @NotNull(message = "La date de vérification est obligatoire")
    @Column(nullable = false)
    private LocalDateTime dateVerification;

    @NotBlank(message = "Le résultat est obligatoire")
    @Column(nullable = false)
    private String resultat;

    @Column(length = 1000)
    private String commentaire;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Verification() {}

    public Verification(String typeObjet, String idObjet, LocalDateTime dateVerification,
                        String resultat, String commentaire) {
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.dateVerification = dateVerification;
        this.resultat = resultat;
        this.commentaire = commentaire;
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

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}