package com.santeconnect.pharmacie_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "ligne_dispensation")
public class LigneDispensation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dispensation_id", nullable = false)
    private Dispensation dispensation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lot_id", nullable = false)
    private Lot lot;

    @Positive
    @Column(nullable = false)
    private int quantite;

    protected LigneDispensation() { }

    public LigneDispensation(Lot lot, int quantite) {
        this.lot = lot;
        this.quantite = quantite;
    }

    public Long getId() { return id; }
    public Dispensation getDispensation() { return dispensation; }
    public void setDispensation(Dispensation dispensation) { this.dispensation = dispensation; }
    public Lot getLot() { return lot; }
    public int getQuantite() { return quantite; }
}