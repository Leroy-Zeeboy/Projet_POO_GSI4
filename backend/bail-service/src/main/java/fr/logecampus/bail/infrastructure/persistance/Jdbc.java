package fr.logecampus.bail.infrastructure.persistance;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;

/** Conversions communes aux dépôts JDBC (dates en UTC). */
final class Jdbc {

    private Jdbc() {
    }

    static Timestamp ts(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    static Instant instant(ResultSet rs, String colonne) throws SQLException {
        Timestamp t = rs.getTimestamp(colonne);
        return t == null ? null : t.toInstant();
    }

    static LocalDate date(ResultSet rs, String colonne) throws SQLException {
        java.sql.Date d = rs.getDate(colonne);
        return d == null ? null : d.toLocalDate();
    }

    static <E extends Enum<E>> Map<E, Long> compterParStatut(JdbcClient jdbc, String table, Class<E> type) {
        Map<E, Long> resultat = new EnumMap<>(type);
        for (E valeur : type.getEnumConstants()) {
            resultat.put(valeur, 0L);
        }
        jdbc.sql("SELECT statut, count(*) FROM " + table + " GROUP BY statut")
                .query((rs, n) -> Map.entry(Enum.valueOf(type, rs.getString(1)), rs.getLong(2)))
                .list().forEach(e -> resultat.put(e.getKey(), e.getValue()));
        return resultat;
    }
}
