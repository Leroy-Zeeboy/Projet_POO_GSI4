package fr.logecampus.bail.infrastructure.persistance;

import static fr.logecampus.bail.infrastructure.persistance.Jdbc.instant;
import static fr.logecampus.bail.infrastructure.persistance.Jdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.port.DepotReservations;
import fr.logecampus.bail.domaine.reservation.EtatReservation;
import fr.logecampus.bail.domaine.reservation.MotifAnnulation;
import fr.logecampus.bail.domaine.reservation.Reservation;
import fr.logecampus.commun.argent.MontantFcfa;

@Repository
class DepotReservationsJdbc implements DepotReservations {

    private final JdbcClient jdbc;

    DepotReservationsJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Reservation> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM reservation WHERE id = ?").param(id).query(DepotReservationsJdbc::lire).optional();
    }

    @Override
    public void creer(Reservation r) {
        jdbc.sql("""
                INSERT INTO reservation (id, logement_id, bailleur_id, etudiant_id, titre_logement, caution_fcfa, statut,
                    cree_le) VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(r.id(), r.logementId(), r.bailleurId(), r.etudiantId(), r.titreLogement(), r.caution().valeur(),
                        r.etat().name(), ts(r.creeLe()))
                .update();
    }

    @Override
    public void mettreAJour(Reservation r) {
        int lignes = jdbc.sql("""
                UPDATE reservation SET statut = ?, paiement_id = ?, confirme_le = ?, expire_le = ?, motif_annulation = ?,
                    version = version + 1
                WHERE id = ? AND version = ?""")
                .params(r.etat().name(), r.paiementId(), ts(r.confirmeLe()), ts(r.expireLe()),
                        r.motifAnnulation() == null ? null : r.motifAnnulation().name(), r.id(), r.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("La réservation a été modifiée entre-temps.");
        }
    }

    @Override
    public List<Reservation> deLEtudiant(UUID etudiantId) {
        return jdbc.sql("SELECT * FROM reservation WHERE etudiant_id = ? ORDER BY cree_le DESC").param(etudiantId)
                .query(DepotReservationsJdbc::lire).list();
    }

    @Override
    public Optional<Reservation> enAttente(UUID logementId, UUID etudiantId) {
        return jdbc.sql("""
                SELECT * FROM reservation WHERE logement_id = ? AND etudiant_id = ? AND statut = 'EN_ATTENTE_PAIEMENT'
                ORDER BY cree_le DESC LIMIT 1""")
                .params(logementId, etudiantId).query(DepotReservationsJdbc::lire).optional();
    }

    @Override
    public Optional<Reservation> confirmeeDuLogement(UUID logementId) {
        return jdbc.sql("SELECT * FROM reservation WHERE logement_id = ? AND statut = 'CONFIRMEE'").param(logementId)
                .query(DepotReservationsJdbc::lire).optional();
    }

    @Override
    public List<Reservation> echues(Instant maintenant) {
        return jdbc.sql("SELECT * FROM reservation WHERE statut = 'CONFIRMEE' AND expire_le <= ? ORDER BY expire_le")
                .param(ts(maintenant)).query(DepotReservationsJdbc::lire).list();
    }

    @Override
    public Map<EtatReservation, Long> compterParStatut() {
        return Jdbc.compterParStatut(jdbc, "reservation", EtatReservation.class);
    }

    private static Reservation lire(ResultSet rs, int n) throws SQLException {
        String motif = rs.getString("motif_annulation");
        return new Reservation(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("bailleur_id", UUID.class), rs.getObject("etudiant_id", UUID.class),
                rs.getString("titre_logement"), MontantFcfa.de(rs.getLong("caution_fcfa")),
                EtatReservation.valueOf(rs.getString("statut")), rs.getObject("paiement_id", UUID.class),
                instant(rs, "confirme_le"), instant(rs, "expire_le"),
                motif == null ? null : MotifAnnulation.valueOf(motif), instant(rs, "cree_le"), rs.getLong("version"));
    }
}
