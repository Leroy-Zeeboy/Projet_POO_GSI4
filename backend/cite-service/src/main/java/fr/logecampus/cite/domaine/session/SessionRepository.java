package fr.logecampus.cite.domaine.session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port de persistance des sessions de candidatures. */
public interface SessionRepository {

    SessionCandidatures enregistrer(SessionCandidatures session);

    Optional<SessionCandidatures> parId(UUID id);

    List<SessionCandidatures> toutes();
}
