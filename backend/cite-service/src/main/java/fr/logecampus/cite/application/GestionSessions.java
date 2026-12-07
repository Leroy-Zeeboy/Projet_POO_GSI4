package fr.logecampus.cite.application;

import java.time.Clock;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.cite.domaine.candidature.Candidature;
import fr.logecampus.cite.domaine.candidature.CandidatureRepository;
import fr.logecampus.cite.domaine.candidature.EtatCandidature;
import fr.logecampus.cite.domaine.classement.Classement;
import fr.logecampus.cite.domaine.classement.LigneClassement;
import fr.logecampus.cite.domaine.session.EtatSession;
import fr.logecampus.cite.domaine.session.SessionCandidatures;
import fr.logecampus.cite.domaine.session.SessionRepository;
import fr.logecampus.commun.argent.MontantFcfa;

/** EF-49, EF-52 : sessions de candidatures, critères publiés, classement et validation de la liste. */
@Service
@Transactional
public class GestionSessions {

    /** Candidatures prises en compte dans un classement provisoire. */
    static final Set<EtatCandidature> CLASSABLES = EnumSet.of(EtatCandidature.DEPOSEE, EtatCandidature.EN_ETUDE);

    private final SessionRepository sessions;
    private final CandidatureRepository candidatures;
    private final ParametresCite parametres;
    private final Clock horloge;

    public GestionSessions(SessionRepository sessions, CandidatureRepository candidatures, ParametresCite parametres,
            Clock horloge) {
        this.sessions = sessions;
        this.candidatures = candidatures;
        this.parametres = parametres;
        this.horloge = horloge;
    }

    /** Crée une session fermée dont les critères sont publiés immédiatement (RG-14). */
    public SessionCandidatures creer(String residence, String anneeAcademique, int chambresDisponibles,
            MontantFcfa caution) {
        return sessions.enregistrer(SessionCandidatures.creer(UUID.randomUUID(), residence, anneeAcademique,
                chambresDisponibles, caution, parametres.criteres(), horloge.instant()));
    }

    @Transactional(readOnly = true)
    public List<SessionCandidatures> lister() {
        return sessions.toutes().stream()
                .sorted(Comparator.comparing(SessionCandidatures::criteresPubliesLe).reversed())
                .toList();
    }

    @Transactional(readOnly = true)
    public SessionCandidatures obtenir(UUID id) {
        return sessions.parId(id).orElseThrow(Introuvable::session);
    }

    public SessionCandidatures ouvrir(UUID id) {
        SessionCandidatures session = obtenir(id);
        session.ouvrir(horloge.instant());
        return sessions.enregistrer(session);
    }

    /** Clôture : les candidatures déposées passent en étude ; celles à compléter restent hors classement. */
    public SessionCandidatures cloturer(UUID id) {
        SessionCandidatures session = obtenir(id);
        session.cloturer(horloge.instant());
        candidatures.parSessionEtEtats(id, Set.of(EtatCandidature.DEPOSEE)).forEach(c -> {
            c.mettreEnEtude();
            candidatures.enregistrer(c);
        });
        return sessions.enregistrer(session);
    }

    /**
     * Classement affiché en G02 : provisoire (recalculé) tant que la liste n'est pas validée,
     * puis figé sur les rangs enregistrés.
     */
    @Transactional(readOnly = true)
    public List<LigneClassementVue> classement(UUID id) {
        SessionCandidatures session = obtenir(id);
        if (session.etat() == EtatSession.LISTE_VALIDEE) {
            return candidatures.parSession(id).stream()
                    .filter(c -> c.rang() != null)
                    .sorted(Comparator.comparing(Candidature::rang))
                    .map(c -> new LigneClassementVue(c, c.rang(), c.score(), c.rang() <= session.chambresDisponibles()))
                    .toList();
        }
        List<Candidature> classables = candidatures.parSessionEtEtats(id, CLASSABLES);
        return classerProvisoirement(session, classables);
    }

    /** EF-52, EF-55 : la liste validée fige les rangs ; au-delà des chambres, liste d'attente. */
    public List<LigneClassementVue> validerListe(UUID id) {
        SessionCandidatures session = obtenir(id);
        session.validerListe(horloge.instant());
        List<Candidature> enEtude = candidatures.parSessionEtEtats(id, Set.of(EtatCandidature.EN_ETUDE));
        for (LigneClassementVue ligne : classerProvisoirement(session, enEtude)) {
            Candidature c = ligne.candidature();
            c.fixerRang(ligne.rang(), ligne.score(), ligne.retenue());
            candidatures.enregistrer(c);
        }
        sessions.enregistrer(session);
        return classement(id);
    }

    private static List<LigneClassementVue> classerProvisoirement(SessionCandidatures session,
            List<Candidature> classables) {
        Map<UUID, Candidature> parId = classables.stream()
                .collect(Collectors.toMap(Candidature::id, Function.identity()));
        List<LigneClassement> lignes = Classement.classer(
                classables.stream().map(Candidature::pourClassement).toList(), session.criteres());
        return lignes.stream()
                .map(l -> new LigneClassementVue(parId.get(l.candidatureId()), l.rang(), l.score(),
                        l.rang() <= session.chambresDisponibles()))
                .toList();
    }
}
