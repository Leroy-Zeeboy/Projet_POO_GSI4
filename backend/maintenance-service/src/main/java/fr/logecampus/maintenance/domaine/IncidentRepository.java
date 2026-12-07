package fr.logecampus.maintenance.domaine;

import java.util.List;
import java.util.Optional;

/** Port de persistance des incidents (MongoDB en infrastructure). */
public interface IncidentRepository {

    Incident enregistrer(Incident incident);

    Optional<Incident> parId(String id);

    /** Plus récents d'abord. */
    List<Incident> duLocataire(String locataireId);

    /** Plus récents d'abord ; statut facultatif. */
    List<Incident> duBailleur(String bailleurId, StatutIncident statut);

    long nombreOuverts();

    /** Délais (minutes) des incidents clos, pour la moyenne du tableau de bord (EF-59). */
    List<Long> delaisTraitementMinutes();
}
