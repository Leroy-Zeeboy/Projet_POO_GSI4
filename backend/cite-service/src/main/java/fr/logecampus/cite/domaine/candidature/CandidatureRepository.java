package fr.logecampus.cite.domaine.candidature;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port de persistance des candidatures. */
public interface CandidatureRepository {

    Candidature enregistrer(Candidature candidature);

    Optional<Candidature> parId(UUID id);

    List<Candidature> parSession(UUID sessionId);

    List<Candidature> parSessionEtEtats(UUID sessionId, Collection<EtatCandidature> etats);

    List<Candidature> parEtudiant(String etudiantId);

    boolean existe(UUID sessionId, String etudiantId);

    long nombreAttribuees(UUID sessionId);

    boolean chambreAttribuee(UUID sessionId, String chambre);

    /** Attributions non acceptées dont la date limite est passée (EF-53). */
    List<Candidature> attributionsExpirees(Instant maintenant);
}
