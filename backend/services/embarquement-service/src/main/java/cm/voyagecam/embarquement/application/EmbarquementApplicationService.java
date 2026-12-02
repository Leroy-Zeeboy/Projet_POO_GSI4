package cm.voyagecam.embarquement.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.embarquement.domain.model.*;
import cm.voyagecam.embarquement.domain.port.*;
import cm.voyagecam.embarquement.domain.service.VerificateurQrHmac;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EmbarquementApplicationService {

    private final EmbarquementRepositoryPort repo;
    private final EmbarquementEventPublisherPort publisher;
    private final VerificateurQrHmac verificateur = new VerificateurQrHmac();
    private final String qrSecret;

    public EmbarquementApplicationService(
            EmbarquementRepositoryPort repo,
            EmbarquementEventPublisherPort publisher,
            @Value("${voyagecam.qr.hmac-secret:dev-secret}") String qrSecret) {
        this.repo = repo;
        this.publisher = publisher;
        this.qrSecret = qrSecret;
    }

    public void enregistrerBilletEmis(UUID billetId, UUID departId, int siegeNumero, String nomPassager, String qrCode) {
        repo.sauvegarderBilletAutorise(new BilletAutorise(billetId, departId, siegeNumero, nomPassager, qrCode, false));
    }

    public void marquerBilletAnnule(UUID billetId) {
        repo.trouverBilletAutorise(billetId).ifPresent(b -> repo.sauvegarderBilletAutorise(b.marquerAnnule()));
    }

    public List<BilletAutorise> listerBilletsHorsLigne(UUID departId) {
        return repo.listerBilletsValides(departId);
    }

    public EmbarquementPassager embarquerParQr(UUID departId, String qrCode, String numeroCni, String contactUrgence, Instant scanneAt) {
        UUID billetId = verificateur.verifierEtExtraireBilletId(qrCode, departId, qrSecret);
        BilletAutorise billet = repo.trouverBilletAutorise(billetId)
                .orElseThrow(() -> new BusinessException(404, "BILLET_INCONNU", "Billet non autorisé sur ce départ"));
        if (billet.annule()) {
            throw new BusinessException(409, "BILLET_ANNULE", "Ce billet a été annulé");
        }
        if (repo.estDejaEmbarque(billetId)) {
            throw new BusinessException(409, "BILLET_DEJA_EMBARQUE", "Ce billet a déjà été scanné");
        }

        EmbarquementPassager saved = repo.sauvegarderEmbarquement(new EmbarquementPassager(
                UUID.randomUUID(), departId, billetId, billet.siegeNumero(),
                billet.nomPassager(), numeroCni, contactUrgence, scanneAt != null ? scanneAt : Instant.now()));
        publisher.publierPassagerEmbarque(saved);
        return saved;
    }

    public Manifeste cloturerManifeste(UUID departId) {
        Manifeste m = repo.chargerManifeste(departId);
        Manifeste cloture = m.cloturer(Instant.now());
        return repo.sauvegarderManifeste(cloture);
    }

    public Manifeste consulterManifeste(UUID departId) {
        return repo.chargerManifeste(departId);
    }
}
