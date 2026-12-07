package fr.logecampus.bail.infrastructure.externe;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import feign.FeignException;
import fr.logecampus.bail.domaine.commun.OtpRefuseException;
import fr.logecampus.bail.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.bail.domaine.commun.ServiceIndisponibleException;
import fr.logecampus.bail.domaine.port.CatalogueLogements;
import fr.logecampus.bail.domaine.port.VerificationOtp;
import fr.logecampus.commun.argent.MontantFcfa;

/** Contrôles immédiats par OpenFeign (architecture.md 1.2). */
@Component
class AdaptateursFeign implements CatalogueLogements, VerificationOtp {

    private final ClientLogement logement;
    private final ClientUtilisateur utilisateur;

    AdaptateursFeign(ClientLogement logement, ClientUtilisateur utilisateur) {
        this.logement = logement;
        this.utilisateur = utilisateur;
    }

    @Override
    public ConditionsLogement conditions(UUID logementId) {
        try {
            ClientLogement.Conditions c = logement.conditions(logementId);
            return new ConditionsLogement(c.logementId(), c.bailleurId(), MontantFcfa.de(c.loyerMensuelFcfa()),
                    c.cautionFcfa() == null ? null : MontantFcfa.de(c.cautionFcfa()), c.statut(), c.titre(),
                    c.visiteDisponible() == null || c.visiteDisponible());
        } catch (FeignException.NotFound e) {
            throw new RessourceIntrouvableException("Logement introuvable.");
        } catch (FeignException e) {
            throw new ServiceIndisponibleException("Logement indisponible pour le moment.", e);
        }
    }

    @Override
    public Instant consommer(UUID otpId, String code, UUID utilisateurId, UUID bailId) {
        try {
            return utilisateur.consommer(otpId, new ClientUtilisateur.Consommation(code, utilisateurId,
                    "SIGNATURE_BAIL", bailId)).verifieLe();
        } catch (FeignException.UnprocessableEntity | FeignException.Gone | FeignException.NotFound e) {
            throw new OtpRefuseException("Code faux, expiré ou épuisé. Demandez un nouveau code.");
        } catch (FeignException e) {
            throw new ServiceIndisponibleException("Vérification du code impossible pour le moment.", e);
        }
    }
}
