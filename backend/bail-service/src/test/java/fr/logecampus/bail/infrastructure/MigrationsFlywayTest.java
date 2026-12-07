package fr.logecampus.bail.infrastructure;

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

/** Schéma Flyway de bail-service : migrations appliquées et RG-07 garantie par la base. */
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
    void un_seul_bail_en_cours_par_logement() throws SQLException {
        UUID logement = UUID.randomUUID();
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            requete.execute(insererBail(logement, insererDossier(requete, logement), "ACTIF"));

            UUID autreDossier = insererDossier(requete, logement);
            assertThatThrownBy(() -> requete.execute(insererBail(logement, autreDossier, "SIGNE")))
                    .isInstanceOf(SQLException.class)
                    .hasMessageContaining("bail_actif_unique");
        }
    }

    @Test
    void un_bail_termine_libere_le_logement() throws SQLException {
        UUID logement = UUID.randomUUID();
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            requete.execute(insererBail(logement, insererDossier(requete, logement), "TERMINE"));
            requete.execute(insererBail(logement, insererDossier(requete, logement), "ACTIF"));

            assertThat(compter(requete, "SELECT count(*) FROM bail WHERE logement_id = '" + logement + "'"))
                    .isEqualTo(2);
        }
    }

    @Test
    void une_seule_reservation_confirmee_par_logement() throws SQLException {
        UUID logement = UUID.randomUUID();
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            requete.execute(insererReservation(logement, "CONFIRMEE"));
            requete.execute(insererReservation(logement, "ANNULEE"));

            assertThatThrownBy(() -> requete.execute(insererReservation(logement, "CONFIRMEE")))
                    .isInstanceOf(SQLException.class)
                    .hasMessageContaining("reservation_active_unique");
        }
    }

    @Test
    void un_creneau_de_visite_hors_liste_est_refuse() throws SQLException {
        try (Connection connexion = connexion(); Statement requete = connexion.createStatement()) {
            assertThatThrownBy(() -> requete.execute(
                    "INSERT INTO visite (id, logement_id, bailleur_id, etudiant_id, date_visite, creneau) VALUES ('"
                            + UUID.randomUUID() + "', '" + UUID.randomUUID() + "', '" + UUID.randomUUID() + "', '"
                            + UUID.randomUUID() + "', current_date, 'H18_20')"))
                    .isInstanceOf(SQLException.class);
        }
    }

    private static UUID insererDossier(Statement requete, UUID logement) throws SQLException {
        UUID dossier = UUID.randomUUID();
        requete.execute("INSERT INTO dossier (id, logement_id, bailleur_id, etudiant_id, contact_etudiant, "
                + "date_entree_souhaitee, statut) VALUES ('" + dossier + "', '" + logement + "', '"
                + UUID.randomUUID() + "', '" + UUID.randomUUID() + "', '600000000', current_date, 'ACCEPTE')");
        return dossier;
    }

    private static String insererBail(UUID logement, UUID dossier, String statut) {
        return "INSERT INTO bail (id, logement_id, dossier_id, etudiant_id, bailleur_id, loyer_mensuel_fcfa, "
                + "caution_fcfa, duree_mois, date_debut, statut) VALUES ('" + UUID.randomUUID() + "', '" + logement
                + "', '" + dossier + "', '" + UUID.randomUUID() + "', '" + UUID.randomUUID()
                + "', 25000, 50000, 12, current_date, '" + statut + "')";
    }

    private static String insererReservation(UUID logement, String statut) {
        return "INSERT INTO reservation (id, logement_id, etudiant_id, caution_fcfa, statut) VALUES ('"
                + UUID.randomUUID() + "', '" + logement + "', '" + UUID.randomUUID() + "', 50000, '" + statut + "')";
    }

    private static int compter(Statement requete, String sql) throws SQLException {
        try (var resultat = requete.executeQuery(sql)) {
            resultat.next();
            return resultat.getInt(1);
        }
    }

    private static Connection connexion() throws SQLException {
        return DriverManager.getConnection(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword());
    }
}
