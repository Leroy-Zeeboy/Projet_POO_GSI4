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
import fr.logecampus.bail.domaine.port.DepotVisites;
import fr.logecampus.bail.domaine.visite.Creneau;
import fr.logecampus.bail.domaine.visite.EtatVisite;
import fr.logecampus.bail.domaine.visite.Visite;

@Repository
class DepotVisitesJdbc implements DepotVisites {

    private final JdbcClient jdbc;

    DepotVisitesJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Visite> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM visite WHERE id = ?").param(id).query(DepotVisitesJdbc::lire).optional();
    }

    @Override
    public void creer(Visite v) {
        jdbc.sql("""
                INSERT INTO visite (id, logement_id, bailleur_id, etudiant_id, titre_logement, date_visite, creneau,
                    statut, cree_le) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(v.id(), v.logementId(), v.bailleurId(), v.etudiantId(), v.titreLogement(), v.date(),
                        v.creneau().name(), v.etat().name(), ts(v.creeLe()))
                .update();
    }

    @Override
    public void mettreAJour(Visite v) {
        int lignes = jdbc.sql("""
                UPDATE visite SET statut = ?, date_reportee = ?, creneau_reporte = ?, decide_le = ?, version = version + 1
                WHERE id = ? AND version = ?""")
                .params(v.etat().name(), v.dateReportee(), v.creneauReporte() == null ? null : v.creneauReporte().name(),
                        ts(v.decideLe()), v.id(), v.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("La visite a été modifiée entre-temps. Rechargez la page.");
        }
    }

    @Override
    public List<Visite> deLEtudiant(UUID etudiantId) {
        return jdbc.sql("SELECT * FROM visite WHERE etudiant_id = ? ORDER BY COALESCE(date_reportee, date_visite), creneau")
                .param(etudiantId).query(DepotVisitesJdbc::lire).list();
    }

    @Override
    public List<Visite> duBailleur(UUID bailleurId, EtatVisite statut) {
        return jdbc.sql("""
                SELECT * FROM visite WHERE bailleur_id = ? AND (CAST(? AS VARCHAR) IS NULL OR statut = ?)
                ORDER BY COALESCE(date_reportee, date_visite), creneau""")
                .params(bailleurId, statut == null ? null : statut.name(), statut == null ? null : statut.name())
                .query(DepotVisitesJdbc::lire).list();
    }

    @Override
    public List<Visite> deLEtudiantPourLogement(UUID etudiantId, UUID logementId) {
        return jdbc.sql("SELECT * FROM visite WHERE etudiant_id = ? AND logement_id = ?")
                .params(etudiantId, logementId).query(DepotVisitesJdbc::lire).list();
    }

    @Override
    public Map<EtatVisite, Long> compterParStatut() {
        return Jdbc.compterParStatut(jdbc, "visite", EtatVisite.class);
    }

    private static Visite lire(ResultSet rs, int n) throws SQLException {
        String creneauReporte = rs.getString("creneau_reporte");
        return new Visite(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("bailleur_id", UUID.class), rs.getObject("etudiant_id", UUID.class),
                rs.getString("titre_logement"), date(rs, "date_visite"), Creneau.valueOf(rs.getString("creneau")),
                EtatVisite.valueOf(rs.getString("statut")), date(rs, "date_reportee"),
                creneauReporte == null ? null : Creneau.valueOf(creneauReporte), instant(rs, "cree_le"),
                instant(rs, "decide_le"), rs.getLong("version"));
    }
}
