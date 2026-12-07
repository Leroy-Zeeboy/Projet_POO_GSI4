package fr.logecampus.paiement.infrastructure.persistance;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import fr.logecampus.commun.argent.MontantFcfa;

/** Conversions communes entre colonnes SQL et types du domaine. */
final class Lignes {

    private Lignes() {
    }

    static UUID uuid(ResultSet rs, String colonne) throws SQLException {
        return rs.getObject(colonne, UUID.class);
    }

    static Instant instant(ResultSet rs, String colonne) throws SQLException {
        Timestamp t = rs.getTimestamp(colonne);
        return t == null ? null : t.toInstant();
    }

    static Timestamp horodatage(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    static MontantFcfa montant(ResultSet rs, String colonne) throws SQLException {
        return MontantFcfa.de(rs.getLong(colonne));
    }

    static String mois(List<YearMonth> mois) {
        return mois == null || mois.isEmpty() ? null : mois.stream().map(YearMonth::toString).collect(Collectors.joining(","));
    }

    static List<YearMonth> mois(String valeur) {
        return valeur == null || valeur.isBlank() ? List.of() : Arrays.stream(valeur.split(",")).map(YearMonth::parse).toList();
    }

    static String nom(Enum<?> valeur) {
        return valeur == null ? null : valeur.name();
    }
}
