package fr.logecampus.logement.application;

import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.logement.domaine.annonce.Campus;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.port.DepotAnnonces;

/** Indicateurs du tableau de bord (EF-59) : taux d'occupation, loyers moyens par campus. */
@Service
public class ServiceStatistiques {

    private final DepotAnnonces annonces;

    public ServiceStatistiques(DepotAnnonces annonces) {
        this.annonces = annonces;
    }

    @Transactional(readOnly = true)
    public Statistiques calculer() {
        Map<EtatAnnonce, Long> parStatut = annonces.compterParStatut();
        return new Statistiques(parStatut, tauxOccupationPourcent(parStatut), annonces.loyerMoyenParCampus());
    }

    /** Annonces louées sur les annonces proposées (publiées, réservées ou louées), en pourcentage arrondi. */
    static int tauxOccupationPourcent(Map<EtatAnnonce, Long> parStatut) {
        long louees = parStatut.getOrDefault(EtatAnnonce.LOUEE, 0L);
        long proposees = louees + parStatut.getOrDefault(EtatAnnonce.PUBLIEE, 0L)
                + parStatut.getOrDefault(EtatAnnonce.RESERVEE, 0L);
        return proposees == 0 ? 0 : (int) Math.round(louees * 100.0 / proposees);
    }

    public record Statistiques(Map<EtatAnnonce, Long> annoncesParStatut, int tauxOccupationPourcent,
            Map<Campus, Long> loyerMoyenMensuelParCampus) {
    }
}
