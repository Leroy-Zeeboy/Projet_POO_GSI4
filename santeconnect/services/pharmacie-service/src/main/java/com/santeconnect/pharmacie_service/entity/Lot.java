package com.santeconnect.pharmacie_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

@Entity
@Table(
        name = "lot",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_lot", columnNames = {"medicament_id", "numero_lot"})
)
public class Lot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "medicament_id", nullable = false)
    private Medicament medicament;

    @NotBlank
    @Column(name = "numero_lot", nullable = false, length = 50)
    private String numeroLot;

    @PositiveOrZero
    @Column(name = "quantite_restante", nullable = false)
    private int quantiteRestante;

    @NotNull
    @Column(name = "date_peremption", nullable = false)
    private LocalDate datePeremption;

    @NotNull
    @Column(name = "date_reception", nullable = false)
    private LocalDate dateReception;

    @Version
    private Long version;   // ajout : évite que deux dispensations simultanées vendent le même stock

    protected Lot() { }

    public Lot(Medicament medicament, String numeroLot, int quantiteRestante,
               LocalDate datePeremption, LocalDate dateReception) {
        this.medicament = medicament;
        this.numeroLot = numeroLot;
        this.quantiteRestante = quantiteRestante;
        this.datePeremption = datePeremption;
        this.dateReception = dateReception;
    }

    public Long getId() { return id; }
    public Medicament getMedicament() { return medicament; }
    public String getNumeroLot() { return numeroLot; }
    public int getQuantiteRestante() { return quantiteRestante; }
    public void setQuantiteRestante(int quantiteRestante) { this.quantiteRestante = quantiteRestante; }
    public LocalDate getDatePeremption() { return datePeremption; }
    public LocalDate getDateReception() { return dateReception; }
}