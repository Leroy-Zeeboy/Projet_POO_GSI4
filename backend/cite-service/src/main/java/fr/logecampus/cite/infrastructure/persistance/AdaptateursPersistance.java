package fr.logecampus.cite.infrastructure.persistance;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.candidature.CandidatureRepository;
import fr.logecampus.cite.domaine.candidature.EtatCandidature;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieux;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieuxRepository;
import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;
import fr.logecampus.cite.domaine.session.SessionCandidatures;
import fr.logecampus.cite.domaine.session.SessionRepository;

/** Adaptateurs JPA des ports de persistance du domaine. */
final class AdaptateursPersistance {

    private AdaptateursPersistance() {
    }

    @Repository
    static class Sessions implements SessionRepository {

        private final SessionJpaRepository jpa;

        Sessions(SessionJpaRepository jpa) {
            this.jpa = jpa;
        }

        @Override
        public SessionCandidatures enregistrer(SessionCandidatures session) {
            SessionJpa entite = jpa.findById(session.id()).orElseGet(SessionJpa::new);
            entite.copier(session);
            return jpa.save(entite).versDomaine();
        }

        @Override
        public Optional<SessionCandidatures> parId(UUID id) {
            return jpa.findById(id).map(SessionJpa::versDomaine);
        }

        @Override
        public List<SessionCandidatures> toutes() {
            return jpa.findAll().stream().map(SessionJpa::versDomaine).toList();
        }
    }

    @Repository
    static class Candidatures implements CandidatureRepository {

        private static final String ATTRIBUEE = EtatCandidature.ATTRIBUEE.name();
        private final CandidatureJpaRepository jpa;

        Candidatures(CandidatureJpaRepository jpa) {
            this.jpa = jpa;
        }

        @Override
        public Candidature enregistrer(Candidature candidature) {
            CandidatureJpa entite = jpa.findById(candidature.id()).orElseGet(CandidatureJpa::new);
            entite.copier(candidature);
            // Écriture immédiate : l'index unique des chambres attribuées doit jouer avant la suite.
            return jpa.saveAndFlush(entite).versDomaine();
        }

        @Override
        public Optional<Candidature> parId(UUID id) {
            return jpa.findById(id).map(CandidatureJpa::versDomaine);
        }

        @Override
        public List<Candidature> parSession(UUID sessionId) {
            return jpa.findBySessionId(sessionId).stream().map(CandidatureJpa::versDomaine).toList();
        }

        @Override
        public List<Candidature> parSessionEtEtats(UUID sessionId, Collection<EtatCandidature> etats) {
            return jpa.findBySessionIdAndEtatIn(sessionId, etats.stream().map(Enum::name).toList()).stream()
                    .map(CandidatureJpa::versDomaine).toList();
        }

        @Override
        public List<Candidature> parEtudiant(String etudiantId) {
            return jpa.findByEtudiantId(etudiantId).stream().map(CandidatureJpa::versDomaine).toList();
        }

        @Override
        public boolean existe(UUID sessionId, String etudiantId) {
            return jpa.existsBySessionIdAndEtudiantId(sessionId, etudiantId);
        }

        @Override
        public long nombreAttribuees(UUID sessionId) {
            return jpa.countBySessionIdAndEtat(sessionId, ATTRIBUEE);
        }

        @Override
        public boolean chambreAttribuee(UUID sessionId, String chambre) {
            return jpa.existsBySessionIdAndChambreAndEtat(sessionId, chambre, ATTRIBUEE);
        }

        @Override
        public List<Candidature> attributionsExpirees(Instant maintenant) {
            return jpa.attributionsExpirees(maintenant).stream().map(CandidatureJpa::versDomaine).toList();
        }
    }

    @Repository
    static class EtatsDesLieux implements EtatDesLieuxRepository {

        private final EtatDesLieuxJpaRepository jpa;

        EtatsDesLieux(EtatDesLieuxJpaRepository jpa) {
            this.jpa = jpa;
        }

        @Override
        public EtatDesLieux enregistrer(EtatDesLieux etatDesLieux) {
            EtatDesLieuxJpa entite = jpa.findById(etatDesLieux.id()).orElseGet(EtatDesLieuxJpa::new);
            entite.copier(etatDesLieux);
            return jpa.saveAndFlush(entite).versDomaine();
        }

        @Override
        public Optional<EtatDesLieux> parId(UUID id) {
            return jpa.findById(id).map(EtatDesLieuxJpa::versDomaine);
        }

        @Override
        public Optional<EtatDesLieux> parCandidatureEtType(UUID candidatureId, TypeEtatDesLieux type) {
            return jpa.findByCandidatureIdAndType(candidatureId, type.name()).map(EtatDesLieuxJpa::versDomaine);
        }

        @Override
        public List<EtatDesLieux> parCandidatures(List<UUID> candidatureIds) {
            return jpa.findByCandidatureIdIn(candidatureIds).stream().map(EtatDesLieuxJpa::versDomaine).toList();
        }
    }
}
