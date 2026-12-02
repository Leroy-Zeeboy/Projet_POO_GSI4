package com.example.etatCivilPlus.referentiel.dto;

import jakarta.validation.constraints.NotBlank;

public class ReferentielRequest {

    @NotBlank(message = "Le code est obligatoire")
    private String code;

    @NotBlank(message = "Le libellé est obligatoire")
    private String libelle;

    @NotBlank(message = "La catégorie est obligatoire")
    private String categorie;

    private String description;

    private Boolean actif;

    public ReferentielRequest() {}

    public ReferentielRequest(String code, String libelle, String categorie, String description, Boolean actif) {
        this.code = code;
        this.libelle = libelle;
        this.categorie = categorie;
        this.description = description;
        this.actif = actif;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
}