package fr.logecampus.cite.infrastructure.persistance;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.candidature.EtatCandidature;
import fr.logecampus.cite.domaine.candidature.NiveauEtude;
import fr.logecampus.cite.domaine.classement.SituationSociale;

@Entity
@Table(name = "candidature")
class CandidatureJpa {

    @Id
    UUID id;
    @Column(name = "session_id")
    UUID sessionId;
    @Column(name = "etudiant_id")
    String etudiantId;
    String matricule;
    String niveau;
    @Column(name = "inscription_active")
    boolean inscriptionActive;
    @Column(name = "eloignement_km")
    int eloignementKm;
    @Column(name = "situation_sociale")
    String situationSociale;
    String etat;
    @Column(name = "deposee_le")
    Instant deposeeLe;
    Integer rang;
    Integer score;
    String chambre;
    @Column(name = "date_limite_acceptation")
    Instant dateLimiteAcceptation;
    @Column(name = "acceptee_le")
    Instant accepteeLe;
    @Column(name = "motif_rejet")
    String motifRejet;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "candidature_piece", joinColumns = @JoinColumn(name = "candidature_id"))
    @OrderColumn(name = "ordre")
    @Column(name = "cle")
    List<String> pieces = new ArrayList<>();
    @Version
    Long version;

    void copier(Candidature c) {
        id = c.id();
        sessionId = c.sessionId();
        etudiantId = c.etudiantId();
        matricule = c.matricule();
        niveau = c.niveau().name();
        inscriptionActive = c.inscriptionActive();
        eloignementKm = c.eloignementKm();
        situationSociale = c.situationSociale().name();
        etat = c.etat().name();
        deposeeLe = c.deposeeLe();
        rang = c.rang();
        score = c.score();
        chambre = c.chambre();
        dateLimiteAcceptation = c.dateLimiteAcceptation();
        accepteeLe = c.accepteeLe();
        motifRejet = c.motifRejet();
        pieces.clear();
        pieces.addAll(c.pieces());
    }

    Candidature versDomaine() {
        return Candidature.reconstituer(id, sessionId, etudiantId, matricule, NiveauEtude.valueOf(niveau),
                inscriptionActive, eloignementKm, SituationSociale.valueOf(situationSociale), pieces,
                EtatCandidature.valueOf(etat), deposeeLe, rang, score, chambre, dateLimiteAcceptation, accepteeLe,
                motifRejet);
    }
}
