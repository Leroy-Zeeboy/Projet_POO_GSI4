package cm.concourscam.paiement;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Faux opérateur pour le développement et les tests. Règles (provisoires) :
 * - numéro finissant par 00 : échec ;
 * - numéro finissant par 99 : l'opérateur ne répond jamais (le paiement finira par expirer) ;
 * - tout autre numéro : confirmé 3 secondes après la demande.
 */
@Component
public class MobileMoneySimulator implements MobileMoneyProvider {

    private static final Duration DELAI_CONFIRMATION = Duration.ofSeconds(3);

    private record Demande(String telephone, Instant heure) {}

    private final Map<String, Demande> demandes = new ConcurrentHashMap<>();

    @Override
    public String demanderPaiement(Operateur operateur, String telephone, long montant) {
        String reference = "SIM-" + UUID.randomUUID();
        demandes.put(reference, new Demande(telephone, Instant.now()));
        return reference;
    }

    @Override
    public ResultatOperateur verifier(String referenceOperateur) {
        Demande d = demandes.get(referenceOperateur);
        if (d == null) {
            return ResultatOperateur.ECHEC; // référence inconnue (ex. redémarrage du service)
        }
        if (d.telephone().endsWith("00")) {
            return ResultatOperateur.ECHEC;
        }
        if (d.telephone().endsWith("99")) {
            return ResultatOperateur.EN_ATTENTE; // ne répond jamais : le paiement expirera
        }
        boolean delaiPasse = Instant.now().isAfter(d.heure().plus(DELAI_CONFIRMATION));
        return delaiPasse ? ResultatOperateur.SUCCES : ResultatOperateur.EN_ATTENTE;
    }
}
