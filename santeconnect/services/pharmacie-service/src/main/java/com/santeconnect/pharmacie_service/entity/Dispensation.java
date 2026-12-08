package com.santeconnect.pharmacie_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dispensation")
public class Dispensation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "reference_ordonnance", nullable = false, length = 100)
    private String referenceOrdonnance;

    @NotNull
    @Column(name = "date_dispensation", nullable = false)
    private LocalDateTime dateDispensation;

    @OneToMany(mappedBy = "dispensation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LigneDispensation> lignes = new ArrayList<>();

    protected Dispensation() { }

    public Dispensation(String referenceOrdonnance, LocalDateTime dateDispensation) {
        this.referenceOrdonnance = referenceOrdonnance;
        this.dateDispensation = dateDispensation;
    }

    public void ajouterLigne(LigneDispensation ligne) {
        lignes.add(ligne);
        ligne.setDispensation(this);
    }

    public Long getId() { return id; }
    public String getReferenceOrdonnance() { return referenceOrdonnance; }
    public LocalDateTime getDateDispensation() { return dateDispensation; }
    public List<LigneDispensation> getLignes() { return lignes; }
}