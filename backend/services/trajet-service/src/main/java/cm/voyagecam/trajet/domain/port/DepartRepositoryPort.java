package cm.voyagecam.trajet.domain.port;

import cm.voyagecam.trajet.domain.model.Depart;
import java.util.*;

public interface DepartRepositoryPort {
    Depart sauvegarder(Depart depart);
    Optional<Depart> trouverParId(UUID id);
    List<Depart> rechercher(String villeDepart, String villeArrivee);
    boolean estSiegeVendu(UUID departId, int numeroSiege);
    void marquerSiegeVendu(UUID departId, int numeroSiege);
}
