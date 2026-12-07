package fr.logecampus.paiement.domaine;

import java.util.Optional;
import java.util.UUID;

/**
 * Compte bailleur lu dans utilisateur-service (contrôle immédiat).
 * Le numéro de retrait sert uniquement au décaissement : jamais exposé ni journalisé en clair (RG-02, RG-10).
 */
public interface ComptesBailleurs {

    Optional<CompteRetrait> compteRetrait(UUID bailleurId);

    record CompteRetrait(UUID bailleurId, boolean valide, Operateur operateur, String numeroRetrait) {

        @Override
        public String toString() {
            return "CompteRetrait[" + bailleurId + ", valide=" + valide + ", " + operateur + ", "
                    + NumeroMasque.masquer(numeroRetrait) + "]";
        }
    }
}
