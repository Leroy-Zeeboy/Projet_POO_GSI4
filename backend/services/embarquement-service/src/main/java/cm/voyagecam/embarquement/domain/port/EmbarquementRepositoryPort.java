package cm.voyagecam.embarquement.domain.port;
import cm.voyagecam.embarquement.domain.model.*;
import java.util.*;

public interface EmbarquementRepositoryPort {
    void sauvegarderBilletAutorise(BilletAutorise billet);
    Optional<BilletAutorise> trouverBilletAutorise(UUID billetId);
    List<BilletAutorise> listerBilletsValides(UUID departId);
    boolean estDejaEmbarque(UUID billetId);
    EmbarquementPassager sauvegarderEmbarquement(EmbarquementPassager passager);
    Manifeste chargerManifeste(UUID departId);
    Manifeste sauvegarderManifeste(Manifeste manifeste);
}
