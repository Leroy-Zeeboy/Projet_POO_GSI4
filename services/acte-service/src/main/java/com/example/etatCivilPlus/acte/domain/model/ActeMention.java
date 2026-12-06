package com.example.etatCivilPlus.acte.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "acte_mentions")
public class ActeMention {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "acte_id", nullable = false)
    private Acte acte;

    @Column(nullable = false, length = 100)
    private String type;

    @Column(nullable = false, length = 2000)
    private String texte;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ActeMention() {}

    public ActeMention(Acte acte, String texte, String type) {
        this.acte = acte;
        this.texte = texte;
        this.type = type;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getTexte() { return texte; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
