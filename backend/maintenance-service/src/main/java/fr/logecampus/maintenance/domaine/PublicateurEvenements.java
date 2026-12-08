package fr.logecampus.maintenance.domaine;

/** Port de publication des événements Kafka de la maintenance (EF-47). */
public interface PublicateurEvenements {

    /** {@code panne.signalee} : le bailleur est averti. */
    void panneSignalee(Incident incident);

    /** {@code incident.statut-change} : le locataire est averti. */
    void statutChange(Incident incident);
}
