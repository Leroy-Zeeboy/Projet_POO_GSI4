package com.example.etatCivilPlus.declaration.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class DeclarationRequest {

    @NotBlank(message = "Le type de déclaration est obligatoire")
    private String type;

    @NotBlank(message = "Le numéro de déclaration est obligatoire")
    private String numero;

    @NotNull(message = "La date de déclaration est obligatoire")
    private LocalDate dateDeclaration;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    private String citoyenId;

    private String contenu;

    private String statut;

    public DeclarationRequest() {}

    public DeclarationRequest(String type, String numero, LocalDate dateDeclaration,
                              String citoyenId, String contenu, String statut) {
        this.type = type;
        this.numero = numero;
        this.dateDeclaration = dateDeclaration;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
        this.statut = statut;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public LocalDate getDateDeclaration() { return dateDeclaration; }
    public void setDateDeclaration(LocalDate dateDeclaration) { this.dateDeclaration = dateDeclaration; }

    public String getCitoyenId() { return citoyenId; }
    public void setCitoyenId(String citoyenId) { this.citoyenId = citoyenId; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}