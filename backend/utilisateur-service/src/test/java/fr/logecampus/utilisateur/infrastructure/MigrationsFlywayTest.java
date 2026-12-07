package fr.logecampus.utilisateur.infrastructure;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatNoException;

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

/** Schéma Flyway d'utilisateur-service : migrations appliquées et cohérence des statuts (EF-06, EF-03). */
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
    void un_bailleur_commence_en_attente() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            assertThatNoException().isThrownBy(() -> requete.execute(insererBailleur("EN_ATTENTE")));
        }
    }

    @Test
    void un_statut_de_bailleur_inconnu_est_refuse() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            assertThatThrownBy(() -> requete.execute(insererBailleur("ACTIF"))).isInstanceOf(SQLException.class);
        }
    }

    @Test
    void un_etudiant_inscrit_a_toujours_un_recu() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            assertThatThrownBy(() -> requete.execute("INSERT INTO etudiant (id, nom_complet, statut_inscription) "
                    + "VALUES ('" + UUID.randomUUID() + "', 'Aïcha Ndongo', 'INSCRIT')"))
                    .isInstanceOf(SQLException.class)
                    .hasMessageContaining("etudiant_inscrit_a_un_recu");
        }
    }

    private static String insererBailleur(String statut) {
        return "INSERT INTO bailleur (id, nom_complet, telephone_retrait, operateur_retrait, type_piece, numero_piece, "
                + "adresse, statut) VALUES ('" + UUID.randomUUID() + "', 'Bailleur de test', '600000000', 'MTN', "
                + "'CNI', 'CNI-TEST', 'Yaoundé', '" + statut + "')";
    }

    private static Connection connexion() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }
}
