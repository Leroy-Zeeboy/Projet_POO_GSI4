package fr.logecampus.cite.infrastructure.persistance;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import fr.logecampus.cite.domaine.classement.Criteres;
import fr.logecampus.cite.domaine.classement.Ponderations;
import fr.logecampus.cite.domaine.session.EtatSession;
import fr.logecampus.cite.domaine.session.SessionCandidatures;
import fr.logecampus.commun.argent.MontantFcfa;

@Entity
@Table(name = "session_candidatures")
class SessionJpa {

    @Id
    UUID id;
    String residence;
    @Column(name = "annee_academique")
    String anneeAcademique;
    @Column(name = "chambres_disponibles")
    int chambresDisponibles;
    @Column(name = "caution_fcfa")
    long cautionFcfa;
    @Column(name = "poids_inscription_active")
    int poidsInscriptionActive;
    @Column(name = "poids_eloignement")
    int poidsEloignement;
    @Column(name = "poids_situation_sociale")
    int poidsSituationSociale;
    @Column(name = "plafond_eloignement_km")
    int plafondEloignementKm;
    @Column(name = "criteres_publies_le")
    Instant criteresPubliesLe;
    String etat;
    @Column(name = "ouverte_le")
    Instant ouverteLe;
    @Column(name = "cloturee_le")
    Instant clotureeLe;
    @Column(name = "liste_validee_le")
    Instant listeValideeLe;
    @Version
    Long version;

    void copier(SessionCandidatures s) {
        id = s.id();
        residence = s.residence();
        anneeAcademique = s.anneeAcademique();
        chambresDisponibles = s.chambresDisponibles();
        cautionFcfa = s.caution().valeur();
        poidsInscriptionActive = s.criteres().ponderations().inscriptionActive();
        poidsEloignement = s.criteres().ponderations().eloignement();
        poidsSituationSociale = s.criteres().ponderations().situationSociale();
        plafondEloignementKm = s.criteres().plafondEloignementKm();
        criteresPubliesLe = s.criteresPubliesLe();
        etat = s.etat().name();
        ouverteLe = s.ouverteLe();
        clotureeLe = s.clotureeLe();
        listeValideeLe = s.listeValideeLe();
    }

    SessionCandidatures versDomaine() {
        Criteres criteres = new Criteres(
                new Ponderations(poidsInscriptionActive, poidsEloignement, poidsSituationSociale), plafondEloignementKm);
        return SessionCandidatures.reconstituer(id, residence, anneeAcademique, chambresDisponibles,
                MontantFcfa.de(cautionFcfa), criteres, criteresPubliesLe, EtatSession.valueOf(etat), ouverteLe,
                clotureeLe, listeValideeLe);
    }
}
