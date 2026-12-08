package fr.logecampus.bail.infrastructure.persistance;

import static fr.logecampus.bail.infrastructure.persistance.Jdbc.date;
import static fr.logecampus.bail.infrastructure.persistance.Jdbc.instant;
import static fr.logecampus.bail.infrastructure.persistance.Jdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.dossier.Dossier;
import fr.logecampus.bail.domaine.dossier.EtatDossier;
import fr.logecampus.bail.domaine.port.DepotDossiers;

@Repository
class DepotDossiersJdbc implements DepotDossiers {

    private final JdbcClient jdbc;

    DepotDossiersJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Dossier> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM dossier WHERE id = ?").param(id).query(DepotDossiersJdbc::lire).optional();
    }

    @Override
    public void creer(Dossier d) {
        jdbc.sql("""
                INSERT INTO dossier (id, logement_id, bailleur_id, etudiant_id, nom_etudiant, titre_logement,
                    contact_etudiant, date_entree_souhaitee, message, statut, cree_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(d.id(), d.logementId(), d.bailleurId(), d.etudiantId(), d.nomEtudiant(), d.titreLogement(),
                        d.contactEtudiant(), d.dateEntreeSouhaitee(), d.message(), d.etat().name(), ts(d.creeLe()))
                .update();
    }

    @Override
    public void mettreAJour(Dossier d) {
        int lignes = jdbc.sql("""
                UPDATE dossier SET statut = ?, motif_decision = ?, decide_le = ?, version = version + 1
                WHERE id = ? AND version = ?""")
                .params(d.etat().name(), d.motifDecision(), ts(d.decideLe()), d.id(), d.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("Le dossier a été modifié entre-temps. Rechargez la page.");
        }
    }

    @Override
    public List<Dossier> deLEtudiant(UUID etudiantId) {
        return jdbc.sql("SELECT * FROM dossier WHERE etudiant_id = ? ORDER BY cree_le DESC").param(etudiantId)
                .query(DepotDossiersJdbc::lire).list();
    }

    @Override
    public List<Dossier> duBailleur(UUID bailleurId, EtatDossier statut) {
        return jdbc.sql("""
                SELECT * FROM dossier WHERE bailleur_id = ? AND (CAST(? AS VARCHAR) IS NULL OR statut = ?)
                ORDER BY cree_le""")
                .params(bailleurId, statut == null ? null : statut.name(), statut == null ? null : statut.name())
                .query(DepotDossiersJdbc::lire).list();
    }

    @Override
    public Map<EtatDossier, Long> compterParStatut() {
        return Jdbc.compterParStatut(jdbc, "dossier", EtatDossier.class);
    }

    private static Dossier lire(ResultSet rs, int n) throws SQLException {
        return new Dossier(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("bailleur_id", UUID.class), rs.getObject("etudiant_id", UUID.class),
                rs.getString("nom_etudiant"), rs.getString("titre_logement"), rs.getString("contact_etudiant"),
                date(rs, "date_entree_souhaitee"), rs.getString("message"), EtatDossier.valueOf(rs.getString("statut")),
                rs.getString("motif_decision"), instant(rs, "cree_le"), instant(rs, "decide_le"), rs.getLong("version"));
    }
}
