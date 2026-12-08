package fr.logecampus.paiement.infrastructure.client;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import feign.FeignException;
import fr.logecampus.paiement.domaine.ComptesBailleurs;
import fr.logecampus.paiement.domaine.Operateur;

@Component
public class ComptesBailleursFeign implements ComptesBailleurs {

    private final UtilisateurClient client;

    public ComptesBailleursFeign(UtilisateurClient client) {
        this.client = client;
    }

    @Override
    public Optional<CompteRetrait> compteRetrait(UUID bailleurId) {
        try {
            UtilisateurClient.CoordonneesRetraitDto dto = client.coordonneesRetrait(bailleurId);
            return Optional.of(new CompteRetrait(dto.bailleurId(), "VALIDE".equals(dto.statut()),
                    Operateur.valueOf(dto.operateurRetrait()), dto.numeroRetrait()));
        } catch (FeignException.NotFound e) {
            return Optional.empty();
        }
    }
}
