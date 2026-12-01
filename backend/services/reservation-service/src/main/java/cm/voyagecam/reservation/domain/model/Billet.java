package cm.voyagecam.reservation.domain.model;

import java.time.Instant;
import java.util.UUID;

public class Billet {
    private final UUID id;
    private final UUID reservationId;
    private final UUID departId;
    private final int siegeNumero;
    private final String nomPassager;
    private final Instant dateDepart;
    private EtatBillet etat;
    private final String qrCode;

    public Billet(UUID id, UUID reservationId, UUID departId, int siegeNumero,
                  String nomPassager, Instant dateDepart, StatutBillet statut, String qrCode) {
        this.id = id;
        this.reservationId = reservationId;
        this.departId = departId;
        this.siegeNumero = siegeNumero;
        this.nomPassager = nomPassager;
        this.dateDepart = dateDepart;
        this.etat = EtatBillet.depuisStatut(statut);
        this.qrCode = qrCode;
    }

    public void embarquer() { this.etat = this.etat.embarquer(); }
    public void annuler(Instant maintenant) { this.etat = this.etat.annuler(dateDepart, maintenant); }
    public void reporter(Instant maintenant) { this.etat = this.etat.reporter(dateDepart, maintenant); }

    public UUID getId() { return id; }
    public UUID getReservationId() { return reservationId; }
    public UUID getDepartId() { return departId; }
    public int getSiegeNumero() { return siegeNumero; }
    public String getNomPassager() { return nomPassager; }
    public Instant getDateDepart() { return dateDepart; }
    public StatutBillet getStatut() { return etat.statut(); }
    public String getQrCode() { return qrCode; }
}
