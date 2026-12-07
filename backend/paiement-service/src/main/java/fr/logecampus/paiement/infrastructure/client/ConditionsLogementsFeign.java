package fr.logecampus.paiement.infrastructure.client;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import feign.FeignException;
import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.ConditionsLogements;

@Component
public class ConditionsLogementsFeign implements ConditionsLogements {

    private final LogementClient client;

    public ConditionsLogementsFeign(LogementClient client) {
        this.client = client;
    }

    @Override
    public Optional<Conditions> lire(UUID logementId) {
        try {
            LogementClient.ConditionsDto dto = client.conditions(logementId);
            return Optional.of(new Conditions(dto.logementId(), dto.bailleurId(),
                    MontantFcfa.de(dto.loyerMensuelFcfa() == null ? 0 : dto.loyerMensuelFcfa()),
                    dto.cautionFcfa() == null ? null : MontantFcfa.de(dto.cautionFcfa()), dto.statut()));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        }
    }
}
