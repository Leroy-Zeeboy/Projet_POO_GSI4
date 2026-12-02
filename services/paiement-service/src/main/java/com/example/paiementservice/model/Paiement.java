package com.example.paiementservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "paiements")
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "La référence de paiement est obligatoire")
    @Column(nullable = false, unique = true)
    private String reference;

    @NotNull(message = "Le montant est obligatoire")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @NotBlank(message = "La devise est obligatoire")
    @Column(nullable = false, length = 3)
    private String devise = "EUR";

    @NotNull(message = "La date de paiement est obligatoire")
    @Column(nullable = false)
    private LocalDate datePaiement;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    @Column(nullable = false)
    private String citoyenId;

    @NotBlank(message = "Le statut est obligatoire")
    @Column(nullable = false)
    private String statut = "EN_ATTENTE";

    @NotBlank(message = "Le mode de paiement est obligatoire")
    @Column(nullable = false)
    private String modePaiement;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Paiement() {}

    public Paiement(String reference, BigDecimal montant, String devise, LocalDate datePaiement,
                    String citoyenId, String statut, String modePaiement) {
        this.reference = reference;
        this.montant = montant;
        this.devise = devise;
        this.datePaiement = datePaiement;
        this.citoyenId = citoyenId;
        this.statut = statut;
        this.modePaiement = modePaiement;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }

    public String getDevise() { return devise; }
    public void setDevise(String devise) { this.devise = devise; }

    public LocalDate getDatePaiement() { return datePaiement; }
    public void setDatePaiement(LocalDate datePaiement) { this.datePaiement = datePaiement; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getModePaiement() { return modePaiement; }
    public void setModePaiement(String modePaiement) { this.modePaiement = modePaiement; }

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