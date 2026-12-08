package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.horodatage;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.nom;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.TypePaiement;

/** Quittances et reçus numérotés (EF-03, EF-37, RG-09). */
@Repository
public class QuittanceRepository {

    public record Quittance(String numero, UUID paiementId, UUID etudiantId, TypePaiement type, long montantFcfa,
            String referenceOperateur, UUID logementId, UUID bailId, List<YearMonth> moisCouverts, Instant emiseLe) {
    }

    private final JdbcClient jdbc;

    public QuittanceRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Numéro unique au format Q-AAAA-000123, tiré d'une séquence PostgreSQL. */
    public String prochainNumero(Instant le) {
        long n = jdbc.sql("SELECT nextval('quittance_numero_seq')").query(Long.class).single();
        return "Q-%d-%06d".formatted(Year.from(le.atOffset(ZoneOffset.UTC)).getValue(), n);
    }

    public void emettre(String numero, Paiement p, Instant le) {
        jdbc.sql("""
                INSERT INTO quittance (numero, paiement_id, etudiant_id, type, montant_fcfa, reference_operateur,
                    logement_id, bail_id, mois_couverts, emise_le)
                VALUES (:n, :p, :e, :type, :montant, :ref, :logement, :bail, :mois, :le)
                """)
                .param("n", numero).param("p", p.id()).param("e", p.etudiantId()).param("type", p.type().name())
                .param("montant", p.montant().valeur()).param("ref", p.referenceOperateur())
                .param("logement", p.logementId()).param("bail", p.bailId()).param("mois", Lignes.mois(p.moisCouverts()))
                .param("le", horodatage(le))
                .update();
    }

    public Optional<Quittance> lire(String numero) {
        return jdbc.sql("SELECT * FROM quittance WHERE numero = :n").param("n", numero).query(this::ligne).optional();
    }

    public List<Quittance> lister(UUID etudiantId, TypePaiement type, int page, int taille) {
        return jdbc.sql("""
                SELECT * FROM quittance WHERE etudiant_id = :e AND (CAST(:type AS VARCHAR) IS NULL OR type = :type)
                ORDER BY emise_le DESC LIMIT :t OFFSET :o
                """).param("e", etudiantId).param("type", nom(type)).param("t", taille).param("o", (long) page * taille)
                .query(this::ligne).list();
    }

    public long compter(UUID etudiantId, TypePaiement type) {
        return jdbc.sql("""
                SELECT count(*) FROM quittance WHERE etudiant_id = :e AND (CAST(:type AS VARCHAR) IS NULL OR type = :type)
                """).param("e", etudiantId).param("type", nom(type)).query(Long.class).single();
    }

    private Quittance ligne(ResultSet rs, int i) throws SQLException {
        return new Quittance(rs.getString("numero"), uuid(rs, "paiement_id"), uuid(rs, "etudiant_id"),
                TypePaiement.valueOf(rs.getString("type")), rs.getLong("montant_fcfa"),
                rs.getString("reference_operateur"), uuid(rs, "logement_id"), uuid(rs, "bail_id"),
                Lignes.mois(rs.getString("mois_couverts")), instant(rs, "emise_le"));
    }
}
