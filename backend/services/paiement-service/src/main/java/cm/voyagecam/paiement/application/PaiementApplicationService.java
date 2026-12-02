package cm.voyagecam.paiement.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.paiement.domain.model.*;
import cm.voyagecam.paiement.domain.port.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class PaiementApplicationService {

    private final PaiementRepositoryPort repo;
    private final PaiementEventPublisherPort eventPublisher;
    private final Map<ModePaiement, PaiementProvider> providers;

    public PaiementApplicationService(
            PaiementRepositoryPort repo,
            PaiementEventPublisherPort eventPublisher,
            List<PaiementProvider> providerList) {
        this.repo = repo;
        this.eventPublisher = eventPublisher;
        this.providers = new EnumMap<>(ModePaiement.class);
        providerList.forEach(p -> this.providers.put(p.mode(), p));
    }

    public Paiement effectuerPaiement(UUID reservationId, int montantFcfa, ModePaiement mode,
                                      String telephone, String idempotencyKey, Instant dateDepart) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BusinessException(400, "IDEMPOTENCY_KEY_MANQUANTE", "En-tête Idempotency-Key obligatoire");
        }
        Optional<Paiement> existant = repo.trouverParIdempotencyKey(idempotencyKey);
        if (existant.isPresent()) {
            return existant.get();
        }

        PaiementProvider provider = providers.get(mode);
        if (provider == null) {
            throw new BusinessException(400, "MODE_PAIEMENT_INCONNU", "Mode de paiement non supporté");
        }

        Paiement initie = repo.sauvegarder(new Paiement(
                UUID.randomUUID(), reservationId, montantFcfa, mode, StatutPaiement.INITIE, idempotencyKey, null, Instant.now()));
        try {
            String ref = provider.debiter(initie.id(), montantFcfa, telephone);
            Paiement reussi = repo.sauvegarder(initie.marquerReussi(ref));
            eventPublisher.publierPaiementConfirme(reussi, dateDepart);
            return reussi;
        } catch (BusinessException ex) {
            repo.sauvegarder(initie.marquerEchoue());
            throw ex;
        }
    }

    public Paiement trouverParId(UUID id) {
        return repo.trouverParId(id)
                .orElseThrow(() -> new BusinessException(404, "PAIEMENT_INTROUVABLE", "Paiement introuvable"));
    }

    public Paiement rembourser(UUID id) {
        Paiement p = trouverParId(id);
        return repo.sauvegarder(p.rembourser());
    }
}
