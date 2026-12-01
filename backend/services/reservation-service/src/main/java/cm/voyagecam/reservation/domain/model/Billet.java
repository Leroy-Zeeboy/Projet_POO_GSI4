package cm.voyagecam.reservation.domain.model;

import java.time.Instant;
import java.util.UUID;

public record Billet(
        UUID id, UUID reservationId, UUID departId, int siegeNumero,
        String passagerNom, String passagerTelephone,
        int montantFcfa, Instant dateDepart, StatutBillet statut, String qrContenu
) {
    public record ResultatAnnulation(Billet billetAnnule, int montantRembourse) {}

    public Billet avecStatut(StatutBillet nouveauStatut) {
        return new Billet(id, reservationId, departId, siegeNumero, passagerNom, passagerTelephone,
                montantFcfa, dateDepart, nouveauStatut, qrContenu);
    }

    public Billet embarquer() { return statut.etat().embarquer(this); }
    public ResultatAnnulation annuler(Instant maintenant) { return statut.etat().annuler(this, maintenant); }
    public Billet reporter(Instant maintenant) { return statut.etat().reporter(this, maintenant); }
}
