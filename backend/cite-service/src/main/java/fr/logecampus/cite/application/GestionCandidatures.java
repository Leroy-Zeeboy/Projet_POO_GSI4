package fr.logecampus.cite.application;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.candidature.CandidatureRepository;
import fr.logecampus.cite.domaine.candidature.EtatCandidature;
import fr.logecampus.cite.domaine.candidature.NiveauEtude;
import fr.logecampus.cite.domaine.classement.SituationSociale;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieuxRepository;
import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;
import fr.logecampus.cite.domaine.session.SessionCandidatures;
import fr.logecampus.cite.domaine.session.SessionRepository;

/** EF-50, 51, 53, 55 : candidature de l'étudiant, attribution avec délai, désistement et liste d'attente. */
@Service
@Transactional
public class GestionCandidatures {

    private final SessionRepository sessions;
    private final CandidatureRepository candidatures;
    private final EtatDesLieuxRepository etatsDesLieux;
    private final GestionSessions gestionSessions;
    private final ControleFichiers fichiers;
    private final ParametresCite parametres;
    private final ApplicationEventPublisher evenements;
    private final Clock horloge;

    @SuppressWarnings("java:S107")
    public GestionCandidatures(SessionRepository sessions, CandidatureRepository candidatures,
            EtatDesLieuxRepository etatsDesLieux, GestionSessions gestionSessions, ControleFichiers fichiers,
            ParametresCite parametres, ApplicationEventPublisher evenements, Clock horloge) {
        this.sessions = sessions;
        this.candidatures = candidatures;
        this.etatsDesLieux = etatsDesLieux;
        this.gestionSessions = gestionSessions;
        this.fichiers = fichiers;
        this.parametres = parametres;
        this.evenements = evenements;
        this.horloge = horloge;
    }

    public Candidature creer(UUID sessionId, String etudiantId, String matricule, NiveauEtude niveau,
            boolean inscriptionActive, int eloignementKm, SituationSociale situationSociale) {
        SessionCandidatures session = session(sessionId);
        session.verifierDepotPossible();
        if (candidatures.existe(sessionId, etudiantId)) {
            throw new RegleCiteException("Vous avez déjà une candidature pour cette session.");
        }
        return candidatures.enregistrer(Candidature.nouvelle(UUID.randomUUID(), sessionId, etudiantId, matricule,
                niveau, inscriptionActive, eloignementKm, situationSociale));
    }

    public Candidature ajouterPiece(UUID id, String etudiantId, FichierRecu fichier) {
        Candidature candidature = sienne(id, etudiantId);
        session(candidature.sessionId()).verifierDepotPossible();
        candidature.ajouterPiece(fichiers.deposerPiece(fichier));
        return candidatures.enregistrer(candidature);
    }

    public Candidature deposer(UUID id, String etudiantId) {
        Candidature candidature = sienne(id, etudiantId);
        session(candidature.sessionId()).verifierDepotPossible();
        candidature.deposer(horloge.instant());
        return candidatures.enregistrer(candidature);
    }

    @Transactional(readOnly = true)
    public List<Candidature> mesCandidatures(String etudiantId) {
        return candidatures.parEtudiant(etudiantId).stream()
                .sorted(Comparator.comparing(Candidature::id))
                .toList();
    }

    @Transactional(readOnly = true)
    public Candidature obtenir(UUID id) {
        return candidatures.parId(id).orElseThrow(Introuvable::candidature);
    }

    /** Lecture par l'étudiant : uniquement sa propre candidature. */
    @Transactional(readOnly = true)
    public Candidature obtenirPourEtudiant(UUID id, String etudiantId) {
        return sienne(id, etudiantId);
    }

    /** EF-51 : rang indicatif, figé après validation de la liste, sinon recalculé ; vide hors classement. */
    @Transactional(readOnly = true)
    public Optional<RangIndicatif> rangIndicatif(Candidature candidature) {
        List<LigneClassementVue> lignes = gestionSessions.classement(candidature.sessionId());
        return lignes.stream()
                .filter(l -> l.candidature().id().equals(candidature.id()))
                .findFirst()
                .map(l -> new RangIndicatif(l.rang(), lignes.size()));
    }

    public Candidature rejeter(UUID id, String motif) {
        Candidature candidature = obtenir(id);
        candidature.rejeter(motif);
        return candidatures.enregistrer(candidature);
    }

    /** EF-53 : attribution d'une chambre par le gestionnaire, après validation de la liste. */
    public Candidature attribuer(UUID id, String chambre) {
        Candidature candidature = obtenir(id);
        SessionCandidatures session = session(candidature.sessionId());
        session.verifierAttributionPossible();
        if (candidatures.nombreAttribuees(session.id()) >= session.chambresDisponibles()) {
            throw new RegleCiteException("Toutes les chambres de la session sont déjà attribuées.");
        }
        return attribuerChambre(candidature, session, chambre);
    }

    public Candidature accepter(UUID id, String etudiantId) {
        Candidature candidature = sienne(id, etudiantId);
        candidature.accepter(horloge.instant());
        return candidatures.enregistrer(candidature);
    }

    /** EF-55 : le désistement libère la chambre, réattribuée au premier de la liste d'attente. */
    public Candidature desister(UUID id, String etudiantId) {
        Candidature candidature = sienne(id, etudiantId);
        if (etatsDesLieux.parCandidatureEtType(id, TypeEtatDesLieux.ENTREE).isPresent()) {
            throw new RegleCiteException("Les clés ont été remises : la sortie passe par l'état des lieux de sortie.");
        }
        boolean avaitUneChambre = candidature.etat() == EtatCandidature.ATTRIBUEE;
        String chambre = candidature.desister();
        Candidature enregistree = candidatures.enregistrer(candidature);
        if (avaitUneChambre) {
            reaffecter(candidature.sessionId(), chambre);
        }
        return enregistree;
    }

    @Transactional(readOnly = true)
    public List<Candidature> listeAttente(UUID sessionId) {
        session(sessionId);
        return candidatures.parSessionEtEtats(sessionId, Set.of(EtatCandidature.LISTE_ATTENTE)).stream()
                .sorted(Comparator.comparing(Candidature::rang))
                .toList();
    }

    /** EF-53, EF-55 : sans acceptation dans le délai, l'attribution expire et la chambre est réaffectée. */
    public int expirerAttributions() {
        List<Candidature> expirees = candidatures.attributionsExpirees(horloge.instant());
        int nombre = 0;
        for (Candidature candidature : expirees) {
            if (candidature.expirerSiDelaiDepasse(horloge.instant())) {
                candidatures.enregistrer(candidature);
                reaffecter(candidature.sessionId(), candidature.chambre());
                nombre++;
            }
        }
        return nombre;
    }

    private void reaffecter(UUID sessionId, String chambre) {
        SessionCandidatures session = session(sessionId);
        listeAttente(sessionId).stream()
                .findFirst()
                .ifPresent(suivante -> attribuerChambre(suivante, session, chambre));
    }

    private Candidature attribuerChambre(Candidature candidature, SessionCandidatures session, String chambre) {
        if (candidatures.chambreAttribuee(session.id(), chambre)) {
            throw new RegleCiteException("La chambre " + chambre + " est déjà attribuée.");
        }
        candidature.attribuer(chambre, horloge.instant(), parametres.delaiAcceptation());
        Candidature enregistree = candidatures.enregistrer(candidature);
        evenements.publishEvent(new CandidatureAttribuee(enregistree.id(), enregistree.etudiantId(),
                enregistree.chambre(), enregistree.dateLimiteAcceptation()));
        return enregistree;
    }

    private Candidature sienne(UUID id, String etudiantId) {
        Candidature candidature = obtenir(id);
        if (!candidature.appartientA(etudiantId)) {
            throw new AccessDeniedException("Cette candidature ne vous appartient pas.");
        }
        return candidature;
    }

    private SessionCandidatures session(UUID sessionId) {
        return sessions.parId(sessionId).orElseThrow(Introuvable::session);
    }
}
