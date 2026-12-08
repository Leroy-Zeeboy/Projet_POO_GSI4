package fr.logecampus.cite.api;

import java.util.Optional;

import fr.logecampus.cite.api.dto.CandidatureDto;
import fr.logecampus.cite.api.dto.CriteresDto;
import fr.logecampus.cite.api.dto.ElementEtatDesLieuxDto;
import fr.logecampus.cite.api.dto.EtatDesLieuxDto;
import fr.logecampus.cite.api.dto.LigneClassementDto;
import fr.logecampus.cite.api.dto.SessionDto;
import fr.logecampus.cite.application.LigneClassementVue;
import fr.logecampus.cite.application.RangIndicatif;
import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.classement.Criteres;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieux;
import fr.logecampus.cite.domaine.session.SessionCandidatures;

/** Conversion domaine → DTO. Aucun téléphone ni numéro Mobile Money n'existe dans ce service (RG-02). */
final class CiteMapper {

    private CiteMapper() {
    }

    static SessionDto session(SessionCandidatures s) {
        Criteres c = s.criteres();
        return new SessionDto(s.id(), s.residence(), s.anneeAcademique(), s.chambresDisponibles(), s.caution().valeur(),
                s.etat().nom(), new CriteresDto(c.ponderations().inscriptionActive(), c.ponderations().eloignement(),
                        c.ponderations().situationSociale(), c.plafondEloignementKm(), s.criteresPubliesLe()),
                s.ouverteLe(), s.clotureeLe(), s.listeValideeLe());
    }

    static CandidatureDto candidature(Candidature c, Optional<RangIndicatif> rang) {
        return new CandidatureDto(c.id(), c.sessionId(), c.matricule(), c.niveau().name(), c.inscriptionActive(),
                c.eloignementKm(), c.situationSociale().name(), c.pieces().size(), c.etat().nom(), c.deposeeLe(),
                rang.map(RangIndicatif::rang).orElse(null), rang.map(RangIndicatif::total).orElse(null), c.chambre(),
                c.dateLimiteAcceptation(), c.accepteeLe(), c.motifRejet());
    }

    static LigneClassementDto ligne(LigneClassementVue l) {
        Candidature c = l.candidature();
        return new LigneClassementDto(l.rang(), l.score(), l.retenue(), c.id(), c.matricule(), c.niveau().name(),
                c.inscriptionActive(), c.eloignementKm(), c.situationSociale().name(), c.etat().nom(), c.chambre(),
                c.dateLimiteAcceptation(), c.accepteeLe());
    }

    static EtatDesLieuxDto etatDesLieux(EtatDesLieux e) {
        if (e == null) {
            return null;
        }
        return new EtatDesLieuxDto(e.id(), e.candidatureId(), e.type().name(), e.statut().nom(),
                e.elements().stream()
                        .map(el -> new ElementEtatDesLieuxDto(el.code(), el.libelle(),
                                el.etat() == null ? null : el.etat().name(), el.commentaire(), el.retenue().valeur()))
                        .toList(),
                e.photos().size(), e.signeLe(),
                e.cautionRestituee() == null ? null : e.cautionRestituee().valeur());
    }
}
