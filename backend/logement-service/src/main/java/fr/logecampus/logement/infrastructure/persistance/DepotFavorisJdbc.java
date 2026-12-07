package fr.logecampus.logement.infrastructure.persistance;

import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.logement.domaine.port.DepotFavoris;

@Repository
class DepotFavorisJdbc implements DepotFavoris {

    private final JdbcClient jdbc;

    DepotFavorisJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void ajouter(UUID etudiantId, UUID logementId) {
        jdbc.sql("INSERT INTO favori (etudiant_id, logement_id) VALUES (?, ?) ON CONFLICT DO NOTHING")
                .params(etudiantId, logementId).update();
    }

    @Override
    public void retirer(UUID etudiantId, UUID logementId) {
        jdbc.sql("DELETE FROM favori WHERE etudiant_id = ? AND logement_id = ?").params(etudiantId, logementId).update();
    }

    @Override
    public List<UUID> logements(UUID etudiantId) {
        return jdbc.sql("SELECT logement_id FROM favori WHERE etudiant_id = ? ORDER BY ajoute_le DESC")
                .param(etudiantId).query(UUID.class).list();
    }
}
