package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Journal d'audit des paiements et retraits (EF-60), en insertion seule. Aucun numéro complet n'y est écrit. */
@Repository
public class AuditRepository {

    public record EntreeAudit(UUID id, String action, String acteur, UUID cibleId, Long montantFcfa, String details,
            Instant le) {
    }

    private final JdbcClient jdbc;

    public AuditRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void tracer(String action, String acteur, UUID cibleId, Long montantFcfa, String details) {
        jdbc.sql("""
                INSERT INTO audit_paiement (id, action, acteur, cible_id, montant_fcfa, details)
                VALUES (:id, :action, :acteur, :cible, :montant, :details)
                """)
                .param("id", UUID.randomUUID()).param("action", action).param("acteur", acteur)
                .param("cible", cibleId).param("montant", montantFcfa).param("details", details)
                .update();
    }

    public List<EntreeAudit> lister(String action, int page, int taille) {
        return jdbc.sql("""
                SELECT * FROM audit_paiement WHERE (CAST(:a AS VARCHAR) IS NULL OR action = :a)
                ORDER BY le DESC, id LIMIT :t OFFSET :o
                """).param("a", action).param("t", taille).param("o", (long) page * taille)
                .query((rs, i) -> new EntreeAudit(uuid(rs, "id"), rs.getString("action"), rs.getString("acteur"),
                        uuid(rs, "cible_id"), (Long) rs.getObject("montant_fcfa"), rs.getString("details"),
                        instant(rs, "le")))
                .list();
    }

    public long compter(String action) {
        return jdbc.sql("SELECT count(*) FROM audit_paiement WHERE (CAST(:a AS VARCHAR) IS NULL OR action = :a)")
                .param("a", action).query(Long.class).single();
    }
}
