package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.Ecriture;

/** Grand livre en insertion seule (un déclencheur PostgreSQL bloque UPDATE et DELETE). */
@Repository
public class GrandLivreRepository {

    private final JdbcClient jdbc;

    public GrandLivreRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void inserer(Ecriture e, UUID operationId) {
        jdbc.sql("""
                INSERT INTO ecriture_grand_livre (id, compte, type, sens, montant_fcfa, bailleur_id, logement_id,
                    reference_operateur, reference, operation_id, cree_le)
                VALUES (:id, :compte, :nature, :sens, :montant, :bailleur, :logement, :refop, :ref, :operation, now())
                """)
                .param("id", UUID.randomUUID()).param("compte", e.compte().name()).param("nature", e.nature().name())
                .param("sens", e.sens().name()).param("montant", e.montant().valeur()).param("bailleur", e.bailleurId())
                .param("logement", e.logementId()).param("refop", e.referenceOperateur()).param("ref", e.reference())
                .param("operation", operationId)
                .update();
    }

    public MontantFcfa soldeBailleur(UUID bailleurId) {
        return MontantFcfa.de(jdbc.sql("""
                SELECT COALESCE(SUM(CASE WHEN sens = 'CREDIT' THEN montant_fcfa ELSE -montant_fcfa END), 0)
                FROM ecriture_grand_livre WHERE compte = 'BAILLEUR' AND bailleur_id = :b
                """).param("b", bailleurId).query(Long.class).single());
    }

    public MontantFcfa liquidites() {
        return MontantFcfa.de(somme("COLLECTE"));
    }

    public MontantFcfa soldesDusBailleurs() {
        return MontantFcfa.de(somme("BAILLEUR"));
    }

    private long somme(String compte) {
        return jdbc.sql("""
                SELECT COALESCE(SUM(CASE WHEN sens = 'CREDIT' THEN montant_fcfa ELSE -montant_fcfa END), 0)
                FROM ecriture_grand_livre WHERE compte = :c
                """).param("c", compte).query(Long.class).single();
    }

    public Instant derniereEcriture(UUID bailleurId) {
        return jdbc.sql("""
                SELECT COALESCE(MAX(cree_le), now()) AS le FROM ecriture_grand_livre
                WHERE (CAST(:b AS UUID) IS NULL OR bailleur_id = :b)
                """).param("b", bailleurId).query((rs, i) -> instant(rs, "le")).single();
    }

    public record Mouvement(UUID id, String sens, String nature, long montantFcfa, UUID logementId, String reference,
            Instant le) {
    }

    public List<Mouvement> mouvements(UUID bailleurId, int page, int taille) {
        return jdbc.sql("""
                SELECT id, sens, type, montant_fcfa, logement_id, reference, cree_le FROM ecriture_grand_livre
                WHERE compte = 'BAILLEUR' AND bailleur_id = :b ORDER BY cree_le DESC, id LIMIT :t OFFSET :o
                """).param("b", bailleurId).param("t", taille).param("o", (long) page * taille)
                .query((rs, i) -> new Mouvement(uuid(rs, "id"), rs.getString("sens"), rs.getString("type"),
                        rs.getLong("montant_fcfa"), uuid(rs, "logement_id"), rs.getString("reference"),
                        instant(rs, "cree_le")))
                .list();
    }

    public long compterMouvements(UUID bailleurId) {
        return jdbc.sql("SELECT count(*) FROM ecriture_grand_livre WHERE compte = 'BAILLEUR' AND bailleur_id = :b")
                .param("b", bailleurId).query(Long.class).single();
    }

    /** Écritures de collecte avec référence opérateur, pour le rapprochement avec l'opérateur. */
    public record EcritureCollecte(String referenceOperateur, String sens, long montantFcfa, Instant le) {
    }

    public List<EcritureCollecte> ecrituresCollecte(LocalDate du, LocalDate au) {
        return jdbc.sql("""
                SELECT reference_operateur, sens, montant_fcfa, cree_le FROM ecriture_grand_livre
                WHERE compte = 'COLLECTE' AND reference_operateur IS NOT NULL
                  AND cree_le >= CAST(:du AS DATE) AND cree_le < CAST(:au AS DATE) + 1
                """).param("du", du).param("au", au)
                .query((rs, i) -> new EcritureCollecte(rs.getString("reference_operateur"), rs.getString("sens"),
                        rs.getLong("montant_fcfa"), instant(rs, "cree_le")))
                .list();
    }
}
