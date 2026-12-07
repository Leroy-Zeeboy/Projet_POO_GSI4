package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.montant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.Echeance;

/** Copie locale des baux signés (bail.signe) et de leurs échéances. */
@Repository
public class BailSuiviRepository {

    public record BailSuivi(UUID bailId, UUID logementId, UUID etudiantId, UUID bailleurId, MontantFcfa loyerMensuel,
            MontantFcfa caution, MontantFcfa penaliteRetard, LocalDate dateDebut, int dureeMois, boolean termine) {
    }

    private final JdbcClient jdbc;

    public BailSuiviRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Vrai si le bail est nouveau ; un bail.signe rejoué ne recrée pas l'échéancier. */
    public boolean creer(BailSuivi b, List<Echeance> echeances) {
        int crees = jdbc.sql("""
                INSERT INTO bail_suivi (bail_id, logement_id, etudiant_id, bailleur_id, loyer_mensuel_fcfa, caution_fcfa,
                    penalite_retard_fcfa, date_debut, duree_mois)
                VALUES (:b, :l, :e, :bl, :loyer, :caution, :penalite, :debut, :duree) ON CONFLICT DO NOTHING
                """)
                .param("b", b.bailId()).param("l", b.logementId()).param("e", b.etudiantId()).param("bl", b.bailleurId())
                .param("loyer", b.loyerMensuel().valeur()).param("caution", b.caution().valeur())
                .param("penalite", b.penaliteRetard().valeur()).param("debut", b.dateDebut()).param("duree", b.dureeMois())
                .update();
        if (crees == 0) {
            return false;
        }
        for (Echeance e : echeances) {
            jdbc.sql("INSERT INTO echeance (bail_id, mois, date_echeance, montant_fcfa) VALUES (:b, :m, :d, :montant)")
                    .param("b", b.bailId()).param("m", e.mois().toString()).param("d", e.dateEcheance())
                    .param("montant", e.montant().valeur())
                    .update();
        }
        return true;
    }

    public Optional<BailSuivi> trouver(UUID bailId) {
        return jdbc.sql("SELECT * FROM bail_suivi WHERE bail_id = :b").param("b", bailId).query(this::lireBail).optional();
    }

    public Optional<BailSuivi> trouverPourMiseAJour(UUID bailId) {
        return jdbc.sql("SELECT * FROM bail_suivi WHERE bail_id = :b FOR UPDATE").param("b", bailId)
                .query(this::lireBail).optional();
    }

    public void terminer(UUID bailId) {
        jdbc.sql("UPDATE bail_suivi SET termine = TRUE WHERE bail_id = :b").param("b", bailId).update();
    }

    public List<Echeance> echeances(UUID bailId) {
        return jdbc.sql("SELECT * FROM echeance WHERE bail_id = :b ORDER BY mois").param("b", bailId)
                .query((rs, i) -> new Echeance(YearMonth.parse(rs.getString("mois")),
                        rs.getObject("date_echeance", LocalDate.class), montant(rs, "montant_fcfa"),
                        rs.getBoolean("payee"), rs.getString("quittance_numero")))
                .list();
    }

    public void marquerPayees(UUID bailId, List<YearMonth> mois, String quittance) {
        for (YearMonth m : mois) {
            jdbc.sql("UPDATE echeance SET payee = TRUE, quittance_numero = :q WHERE bail_id = :b AND mois = :m AND NOT payee")
                    .param("q", quittance).param("b", bailId).param("m", m.toString()).update();
        }
    }

    /** Baux en cours ayant au moins une échéance impayée proche ou dépassée, pour les relances. */
    public List<BailSuivi> bauxAvecImpayes(LocalDate jusquAu) {
        return jdbc.sql("""
                SELECT DISTINCT b.* FROM bail_suivi b JOIN echeance e ON e.bail_id = b.bail_id
                WHERE NOT b.termine AND NOT e.payee AND e.date_echeance <= :d
                """).param("d", jusquAu).query(this::lireBail).list();
    }

    /** Vrai si la relance n'avait pas encore été envoyée. */
    public boolean marquerRelance(UUID bailId, YearMonth mois, String etape) {
        return jdbc.sql("INSERT INTO relance_envoyee (bail_id, mois, etape) VALUES (:b, :m, :e) ON CONFLICT DO NOTHING")
                .param("b", bailId).param("m", mois.toString()).param("e", etape).update() == 1;
    }

    private BailSuivi lireBail(ResultSet rs, int i) throws SQLException {
        return new BailSuivi(uuid(rs, "bail_id"), uuid(rs, "logement_id"), uuid(rs, "etudiant_id"),
                uuid(rs, "bailleur_id"), montant(rs, "loyer_mensuel_fcfa"), montant(rs, "caution_fcfa"),
                montant(rs, "penalite_retard_fcfa"), rs.getObject("date_debut", LocalDate.class),
                rs.getInt("duree_mois"), rs.getBoolean("termine"));
    }
}
