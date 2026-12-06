package com.example.etatCivilPlus.document.domain.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le type de document est obligatoire")
    @Column(nullable = false)
    private String type;

    @NotBlank(message = "Le numéro de document est obligatoire")
    @Column(nullable = false, unique = true)
    private String numero;

    @NotNull(message = "La date du document est obligatoire")
    @Column(nullable = false)
    private LocalDate date;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    @Column(nullable = false)
    private String citoyenId;

    @Column(name = "acte_id")
    private String acteId;

    @Column(nullable = false)
    private String cheminFichier;

    @Column(nullable = false)
    private Long taille;

    @Column(nullable = false, length = 100)
    private String mimeType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Document() {}

    public Document(String type, String numero, LocalDate date, String citoyenId,
                    String cheminFichier, Long taille, String mimeType) {
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.cheminFichier = cheminFichier;
        this.taille = taille;
        this.mimeType = mimeType;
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

    public String getActeId() { return acteId; }
    public void setActeId(String acteId) { this.acteId = acteId; }

    public String getCheminFichier() { return cheminFichier; }
    public void setCheminFichier(String cheminFichier) { this.cheminFichier = cheminFichier; }

    public Long getTaille() { return taille; }
    public void setTaille(Long taille) { this.taille = taille; }

    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}