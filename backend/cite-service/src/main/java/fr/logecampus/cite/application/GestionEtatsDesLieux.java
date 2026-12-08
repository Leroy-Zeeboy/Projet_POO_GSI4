package fr.logecampus.cite.application;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.cite.domaine.RegleCiteException;
import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.candidature.CandidatureRepository;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieux;
import fr.logecampus.cite.domaine.etatdeslieux.EtatDesLieuxRepository;
import fr.logecampus.cite.domaine.etatdeslieux.EtatElement;
import fr.logecampus.cite.domaine.etatdeslieux.TypeEtatDesLieux;
import fr.logecampus.cite.domaine.session.SessionRepository;
import fr.logecampus.commun.argent.MontantFcfa;

/** EF-54 : états des lieux d'entrée et de sortie, photos et restitution de la caution. */
@Service
@Transactional
public class GestionEtatsDesLieux {

    public record Constat(String code, EtatElement etat, String commentaire, MontantFcfa retenue) {
    }

    private final EtatDesLieuxRepository etatsDesLieux;
    private final CandidatureRepository candidatures;
    private final SessionRepository sessions;
    private final ControleFichiers fichiers;
    private final ParametresCite parametres;
    private final ApplicationEventPublisher evenements;
    private final Clock horloge;

    public GestionEtatsDesLieux(EtatDesLieuxRepository etatsDesLieux, CandidatureRepository candidatures,
            SessionRepository sessions, ControleFichiers fichiers, ParametresCite parametres,
            ApplicationEventPublisher evenements, Clock horloge) {
        this.etatsDesLieux = etatsDesLieux;
        this.candidatures = candidatures;
        this.sessions = sessions;
        this.fichiers = fichiers;
        this.parametres = parametres;
        this.evenements = evenements;
        this.horloge = horloge;
    }

    /** L'entrée suppose une chambre acceptée ; la sortie, une entrée signée. */
    public EtatDesLieux ouvrir(UUID candidatureId, TypeEtatDesLieux type) {
        Candidature candidature = candidatures.parId(candidatureId).orElseThrow(Introuvable::candidature);
        if (!candidature.estAcceptee()) {
            throw new RegleCiteException("L'état des lieux suppose une chambre attribuée et acceptée.");
        }
        if (etatsDesLieux.parCandidatureEtType(candidatureId, type).isPresent()) {
            throw new RegleCiteException("Cet état des lieux existe déjà.");
        }
        if (type == TypeEtatDesLieux.SORTIE && !entreeSignee(candidatureId)) {
            throw new RegleCiteException("L'état des lieux d'entrée doit être signé avant celui de sortie.");
        }
        return etatsDesLieux.enregistrer(
                EtatDesLieux.nouveau(UUID.randomUUID(), candidatureId, type, parametres.checklistVierge()));
    }

    @Transactional(readOnly = true)
    public EtatDesLieux obtenir(UUID id) {
        return etatsDesLieux.parId(id).orElseThrow(Introuvable::etatDesLieux);
    }

    @Transactional(readOnly = true)
    public List<EtatDesLieux> parCandidature(UUID candidatureId) {
        return etatsDesLieux.parCandidatures(List.of(candidatureId));
    }

    /** G03 : états des lieux des candidatures ayant accepté leur chambre dans une session. */
    @Transactional(readOnly = true)
    public List<Candidature> chambresRemises(UUID sessionId) {
        sessions.parId(sessionId).orElseThrow(Introuvable::session);
        return candidatures.parSession(sessionId).stream().filter(Candidature::estAcceptee).toList();
    }

    @Transactional(readOnly = true)
    public List<EtatDesLieux> parCandidatures(List<UUID> candidatureIds) {
        return candidatureIds.isEmpty() ? List.of() : etatsDesLieux.parCandidatures(candidatureIds);
    }

    public EtatDesLieux renseigner(UUID id, List<Constat> constats) {
        EtatDesLieux etatDesLieux = obtenir(id);
        constats.forEach(c -> etatDesLieux.renseigner(c.code(), c.etat(), c.commentaire(), c.retenue()));
        return etatsDesLieux.enregistrer(etatDesLieux);
    }

    public EtatDesLieux ajouterPhoto(UUID id, FichierRecu fichier) {
        EtatDesLieux etatDesLieux = obtenir(id);
        String cle = fichiers.deposerPhoto(fichier);
        etatDesLieux.ajouterPhoto(cle, parametres.photosMax());
        return etatsDesLieux.enregistrer(etatDesLieux);
    }

    /** Signature horodatée ; à la sortie, calcule la caution restituée à partir des deux états des lieux. */
    public EtatDesLieux signer(UUID id) {
        EtatDesLieux etatDesLieux = obtenir(id);
        if (etatDesLieux.type() == TypeEtatDesLieux.ENTREE) {
            etatDesLieux.signer(horloge.instant());
        } else {
            Candidature candidature = candidatures.parId(etatDesLieux.candidatureId())
                    .orElseThrow(Introuvable::candidature);
            MontantFcfa caution = sessions.parId(candidature.sessionId()).orElseThrow(Introuvable::session).caution();
            EtatDesLieux entree = etatsDesLieux.parCandidatureEtType(candidature.id(), TypeEtatDesLieux.ENTREE)
                    .orElse(null);
            etatDesLieux.signerSortie(horloge.instant(), entree, caution);
            EtatDesLieux enregistre = etatsDesLieux.enregistrer(etatDesLieux);
            evenements.publishEvent(new CautionCiteRestituee(enregistre.id(), candidature.id(),
                    candidature.etudiantId(), candidature.chambre(), caution, enregistre.cautionRestituee()));
            return enregistre;
        }
        return etatsDesLieux.enregistrer(etatDesLieux);
    }

    private boolean entreeSignee(UUID candidatureId) {
        return etatsDesLieux.parCandidatureEtType(candidatureId, TypeEtatDesLieux.ENTREE)
                .map(e -> e.signeLe() != null)
                .orElse(false);
    }
}
