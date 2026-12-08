package cm.concourscam.paiement;

import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Tâche qui s'exécute toute seule chaque minute. */
@Component
public class ExpirationPaiements {

    private final PaiementRepository paiements;

    public ExpirationPaiements(PaiementRepository paiements) {
        this.paiements = paiements;
    }

    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void expirerLesPaiementsEnRetard() {
        List<Paiement> enRetard = paiements.findByStatutAndExpireLeBefore(
                StatutPaiement.EN_ATTENTE, OffsetDateTime.now());
        enRetard.forEach(Paiement::expirer);
        paiements.saveAll(enRetard);
    }
}
