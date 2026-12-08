package fr.logecampus.maintenance.infrastructure.bail;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import feign.FeignException;
import fr.logecampus.maintenance.domaine.BailActif;
import fr.logecampus.maintenance.domaine.ServiceIndisponibleException;
import fr.logecampus.maintenance.domaine.VerificationBail;

/** Adaptateur OpenFeign du contrôle de bail actif (appel synchrone autorisé : architecture.md, 1.2). */
@Component
class VerificationBailFeign implements VerificationBail {

    private static final Logger LOG = LoggerFactory.getLogger(VerificationBailFeign.class);

    private final BailServiceClient client;

    VerificationBailFeign(BailServiceClient client) {
        this.client = client;
    }

    @Override
    public Optional<BailActif> bailActif(String etudiantId) {
        try {
            BailServiceClient.BailActifReponse r = client.lireBailActif(etudiantId);
            return Optional.of(new BailActif(r.bailId(), r.logementId(), r.bailleurId()));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        } catch (FeignException e) {
            LOG.warn("Contrôle du bail actif impossible : bail-service a répondu {}", e.status());
            throw new ServiceIndisponibleException("Le contrôle du bail est momentanément indisponible. Réessayez.");
        }
    }
}
