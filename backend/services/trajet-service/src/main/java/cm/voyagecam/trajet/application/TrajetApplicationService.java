package cm.voyagecam.trajet.application;

import cm.voyagecam.common.BusinessException;
import cm.voyagecam.trajet.domain.model.Depart;
import cm.voyagecam.trajet.domain.port.DepartRepositoryPort;
import cm.voyagecam.trajet.domain.port.SiegeLockPort;
import cm.voyagecam.trajet.domain.port.TrajetEventPublisherPort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TrajetApplicationService {

    private static final Duration DUREE_BLOCAGE = Duration.ofMinutes(10);

    private final DepartRepositoryPort departRepo;
    private final SiegeLockPort lockPort;
    private final TrajetEventPublisherPort eventPublisher;

    public TrajetApplicationService(DepartRepositoryPort departRepo, SiegeLockPort lockPort, TrajetEventPublisherPort eventPublisher) {
        this.departRepo = departRepo;
        this.lockPort = lockPort;
        this.eventPublisher = eventPublisher;
    }

    public Depart creerDepart(UUID ligneId, String depart, String arrivee, Instant dateDepart, String classe, int sieges, int prix) {
        Depart d = new Depart(UUID.randomUUID(), ligneId, depart, arrivee, dateDepart, classe, sieges, sieges, prix, 0L);
        return departRepo.sauvegarder(d);
    }

    public List<Depart> rechercherDeparts(String villeDepart, String villeArrivee) {
        return departRepo.rechercher(villeDepart, villeArrivee);
    }

    public Instant bloquerSiege(UUID departId, int numeroSiege, UUID reservationId, Instant maintenant) {
        Depart d = departRepo.trouverParId(departId)
                .orElseThrow(() -> new BusinessException(404, "DEPART_INTROUVABLE", "Départ introuvable"));
        d.verifierVenteEnLigneOuverte(maintenant);
        d.validerNumeroSiege(numeroSiege);

        if (departRepo.estSiegeVendu(departId, numeroSiege)) {
            throw new BusinessException(409, "SIEGE_DEJA_BLOQUE", "Ce siège est déjà vendu");
        }
        if (!lockPort.tenterBlocage(departId, numeroSiege, reservationId, DUREE_BLOCAGE)) {
            throw new BusinessException(409, "SIEGE_DEJA_BLOQUE", "Ce siège est temporairement bloqué");
        }

        Instant expireAt = maintenant.plus(DUREE_BLOCAGE);
        eventPublisher.publierSiegeBloque(departId, numeroSiege, reservationId, expireAt);
        eventPublisher.planifierExpirationSiege(departId, numeroSiege, reservationId);
        return expireAt;
    }

    public void confirmerSiege(UUID departId, int numeroSiege) {
        Depart d = departRepo.trouverParId(departId)
                .orElseThrow(() -> new BusinessException(404, "DEPART_INTROUVABLE", "Départ introuvable"));
        departRepo.marquerSiegeVendu(departId, numeroSiege);
        departRepo.sauvegarder(d.decrementerPlaces());
        lockPort.libererBlocage(departId, numeroSiege);
    }

    public void libererSiegeSiNonVendu(UUID departId, int numeroSiege) {
        if (!departRepo.estSiegeVendu(departId, numeroSiege)) {
            lockPort.libererBlocage(departId, numeroSiege);
        }
    }
}
