package com.example.verificationservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class VerificationRequest {

    @NotBlank(message = "Le type d'objet est obligatoire")
    private String typeObjet;

    @NotBlank(message = "L'identifiant de l'objet est obligatoire")
    private String idObjet;

    @NotNull(message = "La date de vérification est obligatoire")
    private LocalDateTime dateVerification;

    @NotBlank(message = "Le résultat est obligatoire")
    private String resultat;

    private String commentaire;

    public VerificationRequest() {}

    public VerificationRequest(String typeObjet, String idObjet, LocalDateTime dateVerification,
                               String resultat, String commentaire) {
        this.typeObjet = typeObjet;
        this.idObjet = idObjet;
        this.dateVerification = dateVerification;
        this.resultat = resultat;
        this.commentaire = commentaire;
    }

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
}