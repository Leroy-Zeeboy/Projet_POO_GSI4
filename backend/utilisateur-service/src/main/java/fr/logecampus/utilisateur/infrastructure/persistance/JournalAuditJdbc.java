package fr.logecampus.utilisateur.infrastructure.persistance;

import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.instant;
import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.ts;

import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.utilisateur.domaine.audit.ActionAuditee;
import fr.logecampus.utilisateur.domaine.audit.EntreeAudit;
import fr.logecampus.utilisateur.domaine.port.JournalAudit;

@Repository
class JournalAuditJdbc implements JournalAudit {

    private final JdbcClient jdbc;

    JournalAuditJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void ajouter(EntreeAudit e) {
        jdbc.sql("INSERT INTO journal_audit (id, action, acteur_id, cible_id, motif, survenu_le) VALUES (?, ?, ?, ?, ?, ?)")
                .params(e.id(), e.action().name(), e.acteurId(), e.cibleId(), e.motif(), ts(e.survenuLe()))
                .update();
    }

    @Override
    public List<EntreeAudit> lister(int page, int taille) {
        return jdbc.sql("SELECT * FROM journal_audit ORDER BY survenu_le DESC, id LIMIT ? OFFSET ?")
                .params(taille, (long) page * taille)
                .query((rs, n) -> new EntreeAudit(rs.getObject("id", UUID.class),
                        ActionAuditee.valueOf(rs.getString("action")), rs.getObject("acteur_id", UUID.class),
                        rs.getObject("cible_id", UUID.class), rs.getString("motif"), instant(rs, "survenu_le")))
                .list();
    }

    @Override
    public long compter() {
        return jdbc.sql("SELECT count(*) FROM journal_audit").query(Long.class).single();
    }
}
