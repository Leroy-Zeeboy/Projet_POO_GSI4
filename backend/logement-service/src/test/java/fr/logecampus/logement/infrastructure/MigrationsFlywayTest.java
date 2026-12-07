package fr.logecampus.logement.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

/** Schéma Flyway de logement-service (PostGIS) : migrations appliquées et règles de saisie (EF-09, EF-10). */
@Testcontainers
class MigrationsFlywayTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("postgis/postgis:16-3.4").asCompatibleSubstituteFor("postgres"));

    @BeforeAll
    static void migrer() {
        Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .load()
                .migrate();
    }

    @Test
    void un_logement_valide_est_enregistre_avec_sa_position() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            UUID logement = UUID.randomUUID();
            requete.execute(insererLogement(logement, 25000));
            requete.execute("UPDATE logement SET position = ST_SetSRID(ST_MakePoint(11.4985, 3.8600), 4326)::geography "
                    + "WHERE id = '" + logement + "'");
            requete.execute("INSERT INTO logement_equipement VALUES ('" + logement + "', 'FORAGE')");

            try (var resultat = requete.executeQuery("SELECT statut FROM logement WHERE id = '" + logement + "'")) {
                resultat.next();
                assertThat(resultat.getString(1)).isEqualTo("PUBLIEE");
            }
        }
    }

    @Test
    void un_loyer_inferieur_a_1000_fcfa_est_refuse() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            assertThatThrownBy(() -> requete.execute(insererLogement(UUID.randomUUID(), 999)))
                    .isInstanceOf(SQLException.class);
        }
    }

    @Test
    void un_equipement_hors_liste_est_refuse() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            UUID logement = UUID.randomUUID();
            requete.execute(insererLogement(logement, 30000));
            assertThatThrownBy(() -> requete.execute(
                    "INSERT INTO logement_equipement VALUES ('" + logement + "', 'PISCINE')"))
                    .isInstanceOf(SQLException.class);
        }
    }

    @Test
    void une_photo_doit_etre_une_image() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            UUID logement = UUID.randomUUID();
            requete.execute(insererLogement(logement, 30000));
            assertThatThrownBy(() -> requete.execute("INSERT INTO photo (id, logement_id, ordre, cle_originale, "
                    + "type_mime, taille_octets) VALUES ('" + UUID.randomUUID() + "', '" + logement
                    + "', 1, 'photos/x.pdf', 'application/pdf', 1000)"))
                    .isInstanceOf(SQLException.class);
        }
    }

    private static String insererLogement(UUID id, long loyerMensuelFcfa) {
        return "INSERT INTO logement (id, bailleur_id, titre, type, campus, adresse, distance_minutes, "
                + "loyer_mensuel_fcfa) VALUES ('" + id + "', '" + UUID.randomUUID()
                + "', 'Studio Ngoa-Ekellé', 'STUDIO', 'YAOUNDE_1', 'Ngoa-Ekellé', 8, " + loyerMensuelFcfa + ")";
    }

    private static Connection connexion() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }
}
