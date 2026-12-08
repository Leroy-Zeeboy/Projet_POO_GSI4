package fr.logecampus.utilisateur.infrastructure.interne;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import fr.logecampus.utilisateur.application.ServiceComptesBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.commun.NumeroMasque;

/**
 * RG-10 : paiement-service lit le numéro Mobile Money de retrait du bailleur pour exécuter un retrait.
 * Hors du paquet api (RG-02, ConfidentialiteRg02Test) : jamais routé par la passerelle (/interne/** refusé),
 * réservé au rôle SERVICE (jeton client_credentials d'un service).
 */
@RestController
class ControleurCoordonneesRetrait {

    private final ServiceComptesBailleur bailleurs;

    ControleurCoordonneesRetrait(ServiceComptesBailleur bailleurs) {
        this.bailleurs = bailleurs;
    }

    @GetMapping("/interne/bailleurs/{bailleurId}/coordonnees-retrait")
    @PreAuthorize("hasRole('SERVICE')")
    CoordonneesRetrait coordonneesRetrait(@PathVariable UUID bailleurId) {
        Bailleur bailleur = bailleurs.lire(bailleurId);
        return new CoordonneesRetrait(bailleur.id(), bailleur.etat().name(),
                bailleur.identite().operateurRetrait().name(), bailleur.identite().telephoneRetrait());
    }

    record CoordonneesRetrait(UUID bailleurId, String statut, String operateurRetrait, String numeroRetrait) {

        @Override
        public String toString() {
            return "CoordonneesRetrait[" + bailleurId + ", " + statut + ", " + operateurRetrait + ", "
                    + NumeroMasque.masquer(numeroRetrait) + "]";
        }
    }
}
