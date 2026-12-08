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

import fr.logecampus.bail.domaine.bail.Bail;
import fr.logecampus.bail.domaine.bail.EtatBail;
import fr.logecampus.bail.domaine.bail.EtatDesLieux;
import fr.logecampus.bail.domaine.bail.NatureEtatDesLieux;
import fr.logecampus.bail.domaine.commun.ConflitException;
import fr.logecampus.bail.domaine.port.DepotBaux;
import fr.logecampus.commun.argent.MontantFcfa;

@Repository
class DepotBauxJdbc implements DepotBaux {

    private final JdbcClient jdbc;

    DepotBauxJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Bail> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM bail WHERE id = ?").param(id).query(DepotBauxJdbc::lire).optional();
    }

    @Override
    public void creer(Bail b) {
        jdbc.sql("""
                INSERT INTO bail (id, logement_id, dossier_id, etudiant_id, bailleur_id, titre_logement,
                    loyer_mensuel_fcfa, caution_fcfa, duree_mois, date_debut, penalite_retard_fcfa, statut, cree_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(b.id(), b.logementId(), b.dossierId(), b.etudiantId(), b.bailleurId(), b.titreLogement(),
                        b.loyerMensuel().valeur(), b.caution().valeur(), b.dureeMois(), b.dateDebut(),
                        b.penaliteRetard().valeur(), b.etat().name(), ts(b.creeLe()))
                .update();
    }

    @Override
    public void mettreAJour(Bail b) {
        int lignes = jdbc.sql("""
                UPDATE bail SET statut = ?, signe_etudiant_le = ?, signe_bailleur_le = ?, caution_payee = ?, actif_le = ?,
                    date_effet_resiliation = ?, resiliation_demandee_le = ?, date_sortie = ?, termine_le = ?,
                    version = version + 1
                WHERE id = ? AND version = ?""")
                .params(b.etat().name(), ts(b.signeEtudiantLe()), ts(b.signeBailleurLe()), b.cautionPayee(),
                        ts(b.actifLe()), b.dateEffetResiliation(), ts(b.resiliationDemandeeLe()), b.dateSortie(),
                        ts(b.termineLe()), b.id(), b.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("Le bail a été modifié entre-temps. Rechargez la page.");
        }
    }

    @Override
    public List<Bail> duUtilisateur(UUID utilisateurId) {
        return jdbc.sql("SELECT * FROM bail WHERE etudiant_id = ? OR bailleur_id = ? ORDER BY cree_le DESC")
                .params(utilisateurId, utilisateurId).query(DepotBauxJdbc::lire).list();
    }

    @Override
    public boolean enCoursSurLogement(UUID logementId) {
        return jdbc.sql("SELECT count(*) FROM bail WHERE logement_id = ? AND statut IN ('SIGNE', 'ACTIF', 'EN_RETARD')")
                .param(logementId).query(Long.class).single() > 0;
    }

    @Override
    public Optional<Bail> signeSansCaution(UUID logementId, UUID etudiantId) {
        return jdbc.sql("""
                SELECT * FROM bail WHERE logement_id = ? AND etudiant_id = ? AND statut = 'SIGNE' AND NOT caution_payee""")
                .params(logementId, etudiantId).query(DepotBauxJdbc::lire).optional();
    }

    @Override
    public Optional<Bail> enCoursDeLEtudiant(UUID etudiantId) {
        return jdbc.sql("""
                SELECT * FROM bail WHERE etudiant_id = ? AND statut IN ('ACTIF', 'EN_RETARD')
                ORDER BY actif_le DESC LIMIT 1""")
                .param(etudiantId).query(DepotBauxJdbc::lire).optional();
    }

    @Override
    public List<EtatDesLieux> etatsDesLieux(UUID bailId) {
        return jdbc.sql("SELECT * FROM etat_des_lieux WHERE bail_id = ? ORDER BY realise_le").param(bailId)
                .query((rs, n) -> {
                    UUID id = rs.getObject("id", UUID.class);
                    return new EtatDesLieux(id, bailId, NatureEtatDesLieux.valueOf(rs.getString("nature")),
                            rs.getString("observations"), MontantFcfa.de(rs.getLong("degradations_fcfa")),
                            instant(rs, "realise_le"), photos(id));
                }).list();
    }

    @Override
    public void ajouterEtatDesLieux(EtatDesLieux e) {
        jdbc.sql("""
                INSERT INTO etat_des_lieux (id, bail_id, nature, observations, degradations_fcfa, realise_le)
                VALUES (?, ?, ?, ?, ?, ?)""")
                .params(e.id(), e.bailId(), e.nature().name(), e.observations(), e.degradations().valeur(),
                        ts(e.realiseLe()))
                .update();
        for (String cle : e.clesPhotos()) {
            jdbc.sql("INSERT INTO photo_etat_des_lieux (id, etat_des_lieux_id, cle_objet) VALUES (?, ?, ?)")
                    .params(UUID.randomUUID(), e.id(), cle).update();
        }
    }

    @Override
    public Map<EtatBail, Long> compterParStatut() {
        return Jdbc.compterParStatut(jdbc, "bail", EtatBail.class);
    }

    private List<String> photos(UUID etatDesLieuxId) {
        return jdbc.sql("SELECT cle_objet FROM photo_etat_des_lieux WHERE etat_des_lieux_id = ? ORDER BY deposee_le, cle_objet")
                .param(etatDesLieuxId).query(String.class).list();
    }

    private static Bail lire(ResultSet rs, int n) throws SQLException {
        return new Bail(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class),
                rs.getObject("dossier_id", UUID.class), rs.getObject("etudiant_id", UUID.class),
                rs.getObject("bailleur_id", UUID.class), rs.getString("titre_logement"),
                MontantFcfa.de(rs.getLong("loyer_mensuel_fcfa")), MontantFcfa.de(rs.getLong("caution_fcfa")),
                rs.getInt("duree_mois"), date(rs, "date_debut"), MontantFcfa.de(rs.getLong("penalite_retard_fcfa")),
                EtatBail.valueOf(rs.getString("statut")), instant(rs, "signe_etudiant_le"),
                instant(rs, "signe_bailleur_le"), rs.getBoolean("caution_payee"), instant(rs, "actif_le"),
                date(rs, "date_effet_resiliation"), instant(rs, "resiliation_demandee_le"), date(rs, "date_sortie"),
                instant(rs, "termine_le"), instant(rs, "cree_le"), rs.getLong("version"));
    }
}
