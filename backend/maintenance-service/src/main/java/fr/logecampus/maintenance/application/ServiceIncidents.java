package fr.logecampus.maintenance.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.OptionalDouble;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.logecampus.maintenance.domaine.AccesIncidentRefuseException;
import fr.logecampus.maintenance.domaine.AucunBailActifException;
import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.Incident;
import fr.logecampus.maintenance.domaine.IncidentIntrouvableException;
import fr.logecampus.maintenance.domaine.IncidentRepository;
import fr.logecampus.maintenance.domaine.Photo;
import fr.logecampus.maintenance.domaine.PublicateurEvenements;
import fr.logecampus.maintenance.domaine.StatutIncident;
import fr.logecampus.maintenance.domaine.StockagePhotos;
import fr.logecampus.maintenance.domaine.TypeIncident;
import fr.logecampus.maintenance.domaine.VerificationBail;

/** Cas d'utilisation des incidents (EF-44 à EF-48, EF-59, RG-13). */
@Service
public class ServiceIncidents {

    private final IncidentRepository incidents;
    private final VerificationBail verificationBail;
    private final StockagePhotos stockagePhotos;
    private final PublicateurEvenements publicateur;
    private final Clock horloge;
    private final long tailleMaxPhotoOctets;

    public ServiceIncidents(IncidentRepository incidents, VerificationBail verificationBail,
            StockagePhotos stockagePhotos, PublicateurEvenements publicateur, Clock horloge,
            @Value("${logecampus.photos.taille-max-octets}") long tailleMaxPhotoOctets) {
        this.incidents = incidents;
        this.verificationBail = verificationBail;
        this.stockagePhotos = stockagePhotos;
        this.publicateur = publicateur;
        this.horloge = horloge;
        this.tailleMaxPhotoOctets = tailleMaxPhotoOctets;
    }

    /** EF-44, RG-13 : seul un locataire à bail actif signale ; le bail vient de bail-service. */
    public Incident signaler(String locataireId, TypeIncident type, String description, byte[] photo) {
        BailActif bail = verificationBail.bailActif(locataireId)
                .orElseThrow(() -> new AucunBailActifException(
                        "Seul un locataire à bail actif peut signaler un incident."));
        Photo photoVerifiee = photo == null || photo.length == 0 ? null : Photo.verifier(photo, tailleMaxPhotoOctets);
        String id = UUID.randomUUID().toString();
        String photoCle = null;
        if (photoVerifiee != null) {
            photoCle = "incidents/" + id;
            stockagePhotos.deposer(photoCle, photoVerifiee);
        }
        Incident incident = incidents.enregistrer(
                Incident.signaler(id, bail, locataireId, type, description, photoCle, maintenant()));
        publicateur.panneSignalee(incident);
        return incident;
    }

    public List<Incident> mesIncidents(String locataireId) {
        return incidents.duLocataire(locataireId);
    }

    public List<Incident> incidentsRecus(String bailleurId, StatutIncident statut) {
        return incidents.duBailleur(bailleurId, statut);
    }

    public Incident lire(String incidentId, String utilisateurId) {
        Incident incident = trouver(incidentId);
        if (!incident.estLocataire(utilisateurId) && !incident.estBailleur(utilisateurId)) {
            throw new AccesIncidentRefuseException("Cet incident ne vous concerne pas.");
        }
        return incident;
    }

    public Photo photo(String incidentId, String utilisateurId) {
        Incident incident = lire(incidentId, utilisateurId);
        return incident.photoCle()
                .map(stockagePhotos::lire)
                .orElseThrow(() -> new IncidentIntrouvableException("Cet incident n'a pas de photo."));
    }

    public Incident planifier(String incidentId, String bailleurId, String reponse, Instant dateIntervention) {
        Incident incident = duBailleur(incidentId, bailleurId);
        incident.planifier(reponse, dateIntervention, maintenant());
        return enregistrerEtPublier(incident);
    }

    public Incident resoudre(String incidentId, String bailleurId, String reponse) {
        Incident incident = duBailleur(incidentId, bailleurId);
        incident.resoudre(reponse, maintenant());
        return enregistrerEtPublier(incident);
    }

    public Incident confirmer(String incidentId, String locataireId) {
        Incident incident = duLocataire(incidentId, locataireId);
        incident.confirmer(maintenant());
        return enregistrerEtPublier(incident);
    }

    public Incident rouvrir(String incidentId, String locataireId, String motif) {
        Incident incident = duLocataire(incidentId, locataireId);
        incident.rouvrir(motif, maintenant());
        return enregistrerEtPublier(incident);
    }

    /** EF-59 : incidents ouverts et délai moyen de résolution (minutes, arrondi). */
    public Indicateurs indicateurs() {
        OptionalDouble moyenne = incidents.delaisTraitementMinutes().stream().mapToLong(Long::longValue).average();
        return new Indicateurs(incidents.nombreOuverts(),
                moyenne.isPresent() ? Math.round(moyenne.getAsDouble()) : null);
    }

    public record Indicateurs(long incidentsOuverts, Long delaiMoyenResolutionMinutes) {
    }

    private Incident enregistrerEtPublier(Incident incident) {
        Incident enregistre = incidents.enregistrer(incident);
        publicateur.statutChange(enregistre);
        return enregistre;
    }

    private Incident duBailleur(String incidentId, String bailleurId) {
        Incident incident = trouver(incidentId);
        if (!incident.estBailleur(bailleurId)) {
            throw new AccesIncidentRefuseException("Cet incident ne concerne pas vos logements.");
        }
        return incident;
    }

    private Incident duLocataire(String incidentId, String locataireId) {
        Incident incident = trouver(incidentId);
        if (!incident.estLocataire(locataireId)) {
            throw new AccesIncidentRefuseException("Seul le locataire qui a signalé l'incident peut faire cette action.");
        }
        return incident;
    }

    private Incident trouver(String incidentId) {
        return incidents.parId(incidentId)
                .orElseThrow(() -> new IncidentIntrouvableException("Incident introuvable."));
    }

    private Instant maintenant() {
        return horloge.instant();
    }
}
