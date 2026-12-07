package fr.logecampus.logement.infrastructure.persistance;

import static fr.logecampus.logement.infrastructure.persistance.Jdbc.instant;
import static fr.logecampus.logement.infrastructure.persistance.Jdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.logement.domaine.moderation.ActionAuditee;
import fr.logecampus.logement.domaine.moderation.EntreeAudit;
import fr.logecampus.logement.domaine.moderation.Signalement;
import fr.logecampus.logement.domaine.moderation.StatutSignalement;
import fr.logecampus.logement.domaine.port.DepotModeration;

@Repository
class DepotModerationJdbc implements DepotModeration {

    private final JdbcClient jdbc;

    DepotModerationJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void signaler(Signalement s) {
        jdbc.sql("INSERT INTO signalement (id, logement_id, etudiant_id, motif, statut, cree_le) VALUES (?, ?, ?, ?, ?, ?)")
                .params(s.id(), s.logementId(), s.etudiantId(), s.motif(), s.statut().name(), ts(s.creeLe()))
                .update();
    }

    @Override
    public List<Signalement> signalements(StatutSignalement statut) {
        return jdbc.sql("SELECT * FROM signalement WHERE (CAST(? AS VARCHAR) IS NULL OR statut = ?) ORDER BY cree_le")
                .params(statut == null ? null : statut.name(), statut == null ? null : statut.name())
                .query(DepotModerationJdbc::lire).list();
    }

    @Override
    public Optional<Signalement> signalement(UUID id) {
        return jdbc.sql("SELECT * FROM signalement WHERE id = ?").param(id).query(DepotModerationJdbc::lire).optional();
    }

    @Override
    public int traiterSignalements(UUID logementId, StatutSignalement statut, Instant maintenant) {
        return jdbc.sql("UPDATE signalement SET statut = ?, traite_le = ? WHERE logement_id = ? AND statut = 'OUVERT'")
                .params(statut.name(), ts(maintenant), logementId).update();
    }

    @Override
    public void traiterSignalement(UUID signalementId, StatutSignalement statut, Instant maintenant) {
        jdbc.sql("UPDATE signalement SET statut = ?, traite_le = ? WHERE id = ?")
                .params(statut.name(), ts(maintenant), signalementId).update();
    }

    @Override
    public void auditer(EntreeAudit e) {
        jdbc.sql("INSERT INTO journal_audit (id, action, acteur_id, cible_id, motif, survenu_le) VALUES (?, ?, ?, ?, ?, ?)")
                .params(e.id(), e.action().name(), e.acteurId(), e.cibleId(), e.motif(), ts(e.survenuLe()))
                .update();
    }

    @Override
    public List<EntreeAudit> journal(int page, int taille) {
        return jdbc.sql("SELECT * FROM journal_audit ORDER BY survenu_le DESC, id LIMIT ? OFFSET ?")
                .params(taille, (long) page * taille)
                .query((rs, n) -> new EntreeAudit(rs.getObject("id", UUID.class),
                        ActionAuditee.valueOf(rs.getString("action")), rs.getObject("acteur_id", UUID.class),
                        rs.getObject("cible_id", UUID.class), rs.getString("motif"), instant(rs, "survenu_le")))
                .list();
    }

    @Override
    public void memoriserBail(UUID bailId, UUID logementId, UUID etudiantId, UUID bailleurId) {
        jdbc.sql("""
                INSERT INTO bail_connu (bail_id, logement_id, etudiant_id, bailleur_id) VALUES (?, ?, ?, ?)
                ON CONFLICT DO NOTHING""")
                .params(bailId, logementId, etudiantId, bailleurId).update();
    }

    @Override
    public Optional<UUID> logementDuBail(UUID bailId) {
        return jdbc.sql("SELECT logement_id FROM bail_connu WHERE bail_id = ?").param(bailId).query(UUID.class)
                .optional();
    }

    private static Signalement lire(ResultSet rs, int ligne) throws SQLException {
        return new Signalement(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("etudiant_id", UUID.class), rs.getString("motif"),
                StatutSignalement.valueOf(rs.getString("statut")), instant(rs, "cree_le"), instant(rs, "traite_le"));
    }
}
