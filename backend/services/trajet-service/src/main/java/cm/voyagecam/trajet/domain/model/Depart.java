package cm.voyagecam.trajet.domain.model;

import cm.voyagecam.common.BusinessException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public record Depart(
        UUID id,
        UUID ligneId,
        String villeDepart,
        String villeArrivee,
        Instant dateDepart,
        String classeBus,
        int nombreSieges,
        int placesDisponibles,
        int prixFcfa,
        long version
) {
    public Depart {
        if (nombreSieges <= 0) throw new BusinessException(400, "CAPACITE_INVALIDE", "Nombre de sièges > 0 requis");
        if (placesDisponibles < 0 || placesDisponibles > nombreSieges) {
            throw new BusinessException(400, "PLACES_INVALIDES", "Places disponibles incohérentes");
        }
        if (prixFcfa < 0) throw new BusinessException(400, "MONTANT_INVALIDE", "Prix négatif interdit");
    }

    public void verifierVenteEnLigneOuverte(Instant maintenant) {
        Instant limite = dateDepart.minus(30, ChronoUnit.MINUTES);
        if (!maintenant.isBefore(limite)) {
            throw new BusinessException(409, "DEPART_FERME", "Vente en ligne fermée 30 minutes avant le départ");
        }
    }

    public void validerNumeroSiege(int numeroSiege) {
        if (numeroSiege < 1 || numeroSiege > nombreSieges) {
            throw new BusinessException(400, "SIEGE_INVALIDE", "Numéro de siège hors limites");
        }
    }

    public Depart decrementerPlaces() {
        if (placesDisponibles <= 0) {
            throw new BusinessException(409, "DEPART_COMPLET", "Aucune place disponible");
        }
        return new Depart(id, ligneId, villeDepart, villeArrivee, dateDepart,
                classeBus, nombreSieges, placesDisponibles - 1, prixFcfa, version);
    }
}
