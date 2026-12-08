package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Vue « transactions du compte de collecte » (EF-57) : paiements et décaissements réunis. */
@Repository
public class TransactionRepository {

    public record Transaction(UUID id, String nature, long montantFcfa, String referenceOperateur, String operateur,
            UUID logementId, UUID bailleurId, String statut, Instant le) {
    }

    public record Filtre(String nature, String statut, String operateur, UUID bailleurId, LocalDate du, LocalDate au) {
    }

    private static final String UNION = """
            SELECT * FROM (
                SELECT id, type AS nature, montant_fcfa, reference_operateur, operateur, logement_id, bailleur_id,
                    statut, cree_le AS le FROM paiement
                UNION ALL
                SELECT id, nature, montant_fcfa, reference_operateur, operateur, logement_id, bailleur_id,
                    statut, demande_le AS le FROM decaissement
            ) t
            WHERE (CAST(:nature AS VARCHAR) IS NULL OR t.nature = :nature)
              AND (CAST(:statut AS VARCHAR) IS NULL OR t.statut = :statut)
              AND (CAST(:operateur AS VARCHAR) IS NULL OR t.operateur = :operateur)
              AND (CAST(:bailleur AS UUID) IS NULL OR t.bailleur_id = :bailleur)
              AND (CAST(:du AS DATE) IS NULL OR t.le >= CAST(:du AS DATE))
              AND (CAST(:au AS DATE) IS NULL OR t.le < CAST(:au AS DATE) + 1)
            """;

    private final JdbcClient jdbc;

    public TransactionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<Transaction> lister(Filtre f, int page, int taille) {
        return parametres(jdbc.sql(UNION + " ORDER BY t.le DESC, t.id LIMIT :t OFFSET :o"), f)
                .param("t", taille).param("o", (long) page * taille)
                .query((rs, i) -> new Transaction(uuid(rs, "id"), rs.getString("nature"), rs.getLong("montant_fcfa"),
                        rs.getString("reference_operateur"), rs.getString("operateur"), uuid(rs, "logement_id"),
                        uuid(rs, "bailleur_id"), rs.getString("statut"), instant(rs, "le")))
                .list();
    }

    public long compter(Filtre f) {
        return parametres(jdbc.sql("SELECT count(*) FROM (" + UNION + ") c"), f).query(Long.class).single();
    }

    private static JdbcClient.StatementSpec parametres(JdbcClient.StatementSpec spec, Filtre f) {
        return spec.param("nature", f.nature()).param("statut", f.statut()).param("operateur", f.operateur())
                .param("bailleur", f.bailleurId()).param("du", f.du()).param("au", f.au());
    }
}
