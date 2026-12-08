package fr.logecampus.logement.domaine.port;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import fr.logecampus.logement.domaine.moderation.EntreeAudit;
import fr.logecampus.logement.domaine.moderation.Signalement;
import fr.logecampus.logement.domaine.moderation.StatutSignalement;

/** Signalements (EF-32) et journal d'audit de la modération (EF-60, insertion seule). */
public interface DepotModeration {

    void signaler(Signalement signalement);

    List<Signalement> signalements(StatutSignalement statut);

    Optional<Signalement> signalement(UUID id);

    /** Clôt les signalements ouverts d'une annonce ; renvoie le nombre de signalements clos. */
    int traiterSignalements(UUID logementId, StatutSignalement statut, Instant maintenant);

    void traiterSignalement(UUID signalementId, StatutSignalement statut, Instant maintenant);

    void auditer(EntreeAudit entree);

    List<EntreeAudit> journal(int page, int taille);

    /** Baux connus par les événements bail.signe : bail.termine ne porte que l'identifiant du bail. */
    void memoriserBail(UUID bailId, UUID logementId, UUID etudiantId, UUID bailleurId);

    Optional<UUID> logementDuBail(UUID bailId);
}
