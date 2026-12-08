package fr.logecampus.utilisateur.application;

import java.time.Clock;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.commun.evenement.Topics;
import fr.logecampus.utilisateur.domaine.etudiant.Campus;
import fr.logecampus.utilisateur.domaine.etudiant.Etudiant;
import fr.logecampus.utilisateur.domaine.etudiant.TypeLogement;
import fr.logecampus.utilisateur.domaine.port.AttributionRoles;
import fr.logecampus.utilisateur.domaine.port.DepotEtudiants;
import fr.logecampus.utilisateur.domaine.port.PublicationEvenements;

/** Profil étudiant et statut « Étudiant inscrit » (EF-02, EF-03, EF-07 ; RG-01, RG-09). */
@Service
public class ServiceEtudiants {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceEtudiants.class);
    private static final String NOM_PAR_DEFAUT = "Étudiant";

    private final DepotEtudiants depot;
    private final AttributionRoles roles;
    private final PublicationEvenements evenements;
    private final Clock horloge;

    public ServiceEtudiants(DepotEtudiants depot, AttributionRoles roles, PublicationEvenements evenements,
            Clock horloge) {
        this.depot = depot;
        this.roles = roles;
        this.evenements = evenements;
        this.horloge = horloge;
    }

    /** Le profil est créé au premier appel, en statut VISITEUR. */
    @Transactional
    public Etudiant profil(UUID etudiantId, String nomConnu) {
        return depot.trouver(etudiantId).orElseGet(() -> {
            Etudiant nouveau = Etudiant.nouveau(etudiantId, nomOuDefaut(nomConnu));
            depot.creer(nouveau);
            return nouveau;
        });
    }

    @Transactional
    public Etudiant modifier(UUID etudiantId, String nomConnu, String nom, Campus campus, TypeLogement type,
            Long budgetMaxFcfa) {
        Etudiant etudiant = profil(etudiantId, nomConnu);
        etudiant.modifierProfil(nom, campus, type, budgetMaxFcfa == null ? null : MontantFcfa.de(budgetMaxFcfa));
        depot.mettreAJour(etudiant);
        return etudiant;
    }

    /**
     * Seul point d'entrée vers le statut INSCRIT : l'événement paiement.confirme de type INSCRIPTION,
     * émis par paiement-service sur le rappel signé de l'opérateur (RG-09). Idempotent.
     */
    @Transactional
    public void confirmerInscription(UUID etudiantId, String recuNumero) {
        Etudiant etudiant = profil(etudiantId, null);
        if (etudiant.estInscrit()) {
            LOG.info("Inscription déjà confirmée pour l'étudiant {}", etudiantId);
            return;
        }
        etudiant.confirmerInscription(recuNumero, horloge.instant());
        depot.mettreAJour(etudiant);
        roles.attribuerEtudiantInscrit(etudiantId);
        evenements.publier(Topics.ETUDIANT_INSCRIT, etudiantId.toString(),
                new Evenements.EtudiantInscrit(etudiantId, recuNumero));
    }

    private static String nomOuDefaut(String nom) {
        return nom == null || nom.isBlank() ? NOM_PAR_DEFAUT : nom;
    }
}
