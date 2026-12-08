package fr.logecampus.logement.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.port.DepotAnnonces;
import fr.logecampus.logement.domaine.port.DepotFavoris;

/** Favoris de l'étudiant inscrit (EF-20) ; ajout et retrait idempotents. */
@Service
public class ServiceFavoris {

    private final DepotFavoris favoris;
    private final DepotAnnonces annonces;
    private final ServiceAnnonces serviceAnnonces;

    public ServiceFavoris(DepotFavoris favoris, DepotAnnonces annonces, ServiceAnnonces serviceAnnonces) {
        this.favoris = favoris;
        this.annonces = annonces;
        this.serviceAnnonces = serviceAnnonces;
    }

    @Transactional
    public void ajouter(UUID etudiantId, UUID logementId) {
        serviceAnnonces.trouver(logementId);
        favoris.ajouter(etudiantId, logementId);
    }

    @Transactional
    public void retirer(UUID etudiantId, UUID logementId) {
        favoris.retirer(etudiantId, logementId);
    }

    @Transactional(readOnly = true)
    public List<Annonce> lister(UUID etudiantId) {
        return annonces.parIdentifiants(favoris.logements(etudiantId));
    }
}
