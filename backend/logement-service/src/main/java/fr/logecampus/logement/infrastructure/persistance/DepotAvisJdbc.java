package fr.logecampus.logement.infrastructure.persistance;

import static fr.logecampus.logement.infrastructure.persistance.Jdbc.instant;
import static fr.logecampus.logement.infrastructure.persistance.Jdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.logement.domaine.avis.Avis;
import fr.logecampus.logement.domaine.avis.EtatAvis;
import fr.logecampus.logement.domaine.port.DepotAvis;

@Repository
class DepotAvisJdbc implements DepotAvis {

    private static final String AFFICHES = "statut IN ('VISIBLE', 'SIGNALE')";

    private final JdbcClient jdbc;

    DepotAvisJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void creer(Avis a) {
        jdbc.sql("""
                INSERT INTO avis (id, logement_id, bailleur_id, etudiant_id, note, commentaire, statut, cree_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(a.id(), a.logementId(), a.bailleurId(), a.etudiantId(), a.note(), a.commentaire(),
                        a.etat().name(), ts(a.creeLe()))
                .update();
    }

    @Override
    public void mettreAJour(Avis a) {
        jdbc.sql("UPDATE avis SET statut = ?, motif_signalement = ?, signale_le = ? WHERE id = ?")
                .params(a.etat().name(), a.motifSignalement(), a.signaleLe() == null ? null : ts(a.signaleLe()), a.id())
                .update();
    }

    @Override
    public Optional<Avis> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM avis WHERE id = ?").param(id).query(DepotAvisJdbc::lire).optional();
    }

    @Override
    public boolean existe(UUID logementId, UUID etudiantId) {
        return jdbc.sql("SELECT count(*) FROM avis WHERE logement_id = ? AND etudiant_id = ?")
                .params(logementId, etudiantId).query(Long.class).single() > 0;
    }

    @Override
    public List<Avis> affichesDuLogement(UUID logementId) {
        return jdbc.sql("SELECT * FROM avis WHERE logement_id = ? AND " + AFFICHES + " ORDER BY cree_le DESC")
                .param(logementId).query(DepotAvisJdbc::lire).list();
    }

    @Override
    public List<Avis> affichesDuBailleur(UUID bailleurId) {
        return jdbc.sql("SELECT * FROM avis WHERE bailleur_id = ? AND " + AFFICHES)
                .param(bailleurId).query(DepotAvisJdbc::lire).list();
    }

    @Override
    public List<Avis> signales() {
        return jdbc.sql("SELECT * FROM avis WHERE statut = 'SIGNALE' ORDER BY signale_le DESC")
                .query(DepotAvisJdbc::lire).list();
    }

    @Override
    public boolean aEuUnBail(UUID etudiantId, UUID bailleurId) {
        return jdbc.sql("SELECT count(*) FROM bail_connu WHERE etudiant_id = ? AND bailleur_id = ?")
                .params(etudiantId, bailleurId).query(Long.class).single() > 0;
    }

    private static Avis lire(ResultSet rs, int ligne) throws SQLException {
        return new Avis(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("bailleur_id", UUID.class), rs.getObject("etudiant_id", UUID.class), rs.getInt("note"),
                rs.getString("commentaire"), EtatAvis.valueOf(rs.getString("statut")),
                rs.getString("motif_signalement"), instant(rs, "cree_le"), instant(rs, "signale_le"));
    }
}
