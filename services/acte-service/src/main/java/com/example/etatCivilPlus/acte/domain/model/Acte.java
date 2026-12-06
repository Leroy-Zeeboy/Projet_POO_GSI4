package com.example.etatCivilPlus.acte.domain.model;

import com.example.etatCivilPlus.acte.enums.StatutValiditeActe;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "actes")
public class Acte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le type d'acte est obligatoire")
    @Column(nullable = false)
    private String type;

    @NotBlank(message = "Le numéro d'acte est obligatoire")
    @Column(nullable = false, unique = true)
    private String numero;

    @NotNull(message = "La date d'acte est obligatoire")
    @Column(nullable = false)
    private LocalDate date;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    @Column(nullable = false)
    private String citoyenId;

    @Column(length = 4000)
    private String contenu;

    @Column(name = "declaration_id")
    private String declarationId;

    @Column(name = "numero_national", unique = true)
    private String numeroNational;

    @Column(name = "qr_code_url")
    private String qrCodeUrl;

    @Column(name = "date_signature")
    private LocalDateTime dateSignature;

    @Column(name = "officier_signataire_id")
    private String officierSignataireId;

    @Column(nullable = false)
    private boolean immuable;

    @Column(name = "statut_validite", nullable = false)
    private String statutValidite = StatutValiditeActe.ACTIF.name();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Constructors
    public Acte() {}

    public Acte(String type, String numero, LocalDate date, String citoyenId, String contenu) {
        this.type = type;
        this.numero = numero;
        this.date = date;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
    }

    // Getters and Setters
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

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getDeclarationId() { return declarationId; }
    public void setDeclarationId(String declarationId) { this.declarationId = declarationId; }

    public String getNumeroNational() { return numeroNational; }
    public void setNumeroNational(String numeroNational) { this.numeroNational = numeroNational; }

    public String getQrCodeUrl() { return qrCodeUrl; }
    public void setQrCodeUrl(String qrCodeUrl) { this.qrCodeUrl = qrCodeUrl; }

    public LocalDateTime getDateSignature() { return dateSignature; }
    public void setDateSignature(LocalDateTime dateSignature) { this.dateSignature = dateSignature; }

    public String getOfficierSignataireId() { return officierSignataireId; }
    public void setOfficierSignataireId(String officierSignataireId) { this.officierSignataireId = officierSignataireId; }

    public boolean isImmuable() { return immuable; }
    public void setImmuable(boolean immuable) { this.immuable = immuable; }

    public String getStatutValidite() { return statutValidite; }
    public void setStatutValidite(String statutValidite) { this.statutValidite = statutValidite; }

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