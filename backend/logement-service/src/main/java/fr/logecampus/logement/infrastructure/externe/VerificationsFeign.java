package fr.logecampus.logement.infrastructure.externe;

import java.util.UUID;

import org.springframework.stereotype.Component;

import feign.FeignException;
import fr.logecampus.logement.domaine.commun.ServiceIndisponibleException;
import fr.logecampus.logement.domaine.port.VerificationBailleur;
import fr.logecampus.logement.domaine.port.VerificationVisites;

/** Contrôles immédiats par OpenFeign (architecture.md 1.2) ; un compte inconnu ne publie pas. */
@Component
class VerificationsFeign implements VerificationBailleur, VerificationVisites {

    private final ClientUtilisateur utilisateur;
    private final ClientBail bail;

    VerificationsFeign(ClientUtilisateur utilisateur, ClientBail bail) {
        this.utilisateur = utilisateur;
        this.bail = bail;
    }

    @Override
    public boolean peutPublier(UUID bailleurId) {
        try {
            return utilisateur.validation(bailleurId).peutPublier();
        } catch (FeignException.NotFound e) {
            return false;
        } catch (FeignException e) {
            throw new ServiceIndisponibleException("Vérification du compte bailleur impossible pour le moment.", e);
        }
    }

    @Override
    public boolean aVisite(UUID etudiantId, UUID logementId) {
        try {
            return bail.visiteEffectuee(etudiantId, logementId).effectuee();
        } catch (FeignException e) {
            throw new ServiceIndisponibleException("Vérification de la visite impossible pour le moment.", e);
        }
    }
}
