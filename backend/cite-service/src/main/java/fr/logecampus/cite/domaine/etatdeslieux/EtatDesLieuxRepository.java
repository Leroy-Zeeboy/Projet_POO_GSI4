package fr.logecampus.cite.domaine.etatdeslieux;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Port de persistance des états des lieux. */
public interface EtatDesLieuxRepository {

    EtatDesLieux enregistrer(EtatDesLieux etatDesLieux);

    Optional<EtatDesLieux> parId(UUID id);

    Optional<EtatDesLieux> parCandidatureEtType(UUID candidatureId, TypeEtatDesLieux type);

    List<EtatDesLieux> parCandidatures(List<UUID> candidatureIds);
}
