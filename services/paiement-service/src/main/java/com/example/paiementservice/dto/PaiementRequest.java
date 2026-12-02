package com.example.paiementservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class PaiementRequest {

    @NotBlank(message = "La référence de paiement est obligatoire")
    private String reference;

    @NotNull(message = "Le montant est obligatoire")
    private BigDecimal montant;

    @NotBlank(message = "La devise est obligatoire")
    private String devise;

    @NotNull(message = "La date de paiement est obligatoire")
    private LocalDate datePaiement;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    private String citoyenId;

    private String statut;

    @NotBlank(message = "Le mode de paiement est obligatoire")
    private String modePaiement;

    public PaiementRequest() {}

    public PaiementRequest(String reference, BigDecimal montant, String devise,
                           LocalDate datePaiement, String citoyenId, String statut,
                           String modePaiement) {
        this.reference = reference;
        this.montant = montant;
        this.devise = devise;
        this.datePaiement = datePaiement;
        this.citoyenId = citoyenId;
        this.statut = statut;
        this.modePaiement = modePaiement;
    }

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
}