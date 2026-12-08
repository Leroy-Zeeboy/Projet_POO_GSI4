package com.santeconnect.pharmacie_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

@Entity
@Table(name = "medicament")
public class Medicament {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @NotBlank
    @Column(nullable = false, length = 150)
    private String nom;

    @PositiveOrZero
    @Column(name = "seuil_minimal", nullable = false)
    private int seuilMinimal;

    protected Medicament() { }   // exigé par JPA

    public Medicament(String code, String nom, int seuilMinimal) {
        this.code = code;
        this.nom = nom;
        this.seuilMinimal = seuilMinimal;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getSeuilMinimal() { return seuilMinimal; }
    public void setSeuilMinimal(int seuilMinimal) { this.seuilMinimal = seuilMinimal; }
}