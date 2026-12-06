package com.example.etatCivilPlus.declaration.domain.model;

import com.example.etatCivilPlus.declaration.enums.DeclarationSource;
import com.example.etatCivilPlus.declaration.enums.DeclarationStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "declarations")
public class Declaration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le type de déclaration est obligatoire")
    @Column(nullable = false)
    private String type;

    @NotBlank(message = "Le numéro de déclaration est obligatoire")
    @Column(nullable = false, unique = true)
    private String numero;

    @NotNull(message = "La date de déclaration est obligatoire")
    @Column(nullable = false)
    private LocalDate dateDeclaration;

    @NotBlank(message = "L'identifiant du citoyen est obligatoire")
    @Column(nullable = false)
    private String citoyenId;

    @Column(length = 4000)
    private String contenu;

    @Column(nullable = false)
    private String statut = DeclarationStatus.EN_COURS.name();

    @Column(name = "date_limite_legale")
    private LocalDate dateLimiteLegale;

    @Column(name = "motif_rejet", length = 1000)
    private String motifRejet;

    @Column(name = "centre_id")
    private String centreId;

    @Column(name = "source_synchro")
    private String sourceSynchro = DeclarationSource.WEB.name();

    @Column(name = "acte_id")
    private String acteId;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Declaration() {}

    public Declaration(String type, String numero, LocalDate dateDeclaration, String citoyenId,
                       String contenu, String statut) {
        this.type = type;
        this.numero = numero;
        this.dateDeclaration = dateDeclaration;
        this.citoyenId = citoyenId;
        this.contenu = contenu;
        this.statut = statut;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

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

    public LocalDate getDateLimiteLegale() { return dateLimiteLegale; }
    public void setDateLimiteLegale(LocalDate dateLimiteLegale) { this.dateLimiteLegale = dateLimiteLegale; }

    public String getMotifRejet() { return motifRejet; }
    public void setMotifRejet(String motifRejet) { this.motifRejet = motifRejet; }

    public String getCentreId() { return centreId; }
    public void setCentreId(String centreId) { this.centreId = centreId; }

    public String getSourceSynchro() { return sourceSynchro; }
    public void setSourceSynchro(String sourceSynchro) { this.sourceSynchro = sourceSynchro; }

    public String getActeId() { return acteId; }
    public void setActeId(String acteId) { this.acteId = acteId; }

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