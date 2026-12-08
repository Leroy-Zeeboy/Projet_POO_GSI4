package fr.logecampus.utilisateur.infrastructure.persistance;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.bailleur.EtatBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.IdentiteBailleur;
import fr.logecampus.utilisateur.domaine.bailleur.NaturePiece;
import fr.logecampus.utilisateur.domaine.bailleur.Operateur;
import fr.logecampus.utilisateur.domaine.bailleur.PieceJustificative;
import fr.logecampus.utilisateur.domaine.bailleur.TypePiece;
import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.port.DepotBailleurs;

@Repository
class DepotBailleursJdbc implements DepotBailleurs {

    private final JdbcClient jdbc;

    DepotBailleursJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Bailleur> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM bailleur WHERE id = ?").param(id).query(DepotBailleursJdbc::lire).optional();
    }

    @Override
    public void creer(Bailleur b) {
        IdentiteBailleur i = b.identite();
        jdbc.sql("""
                INSERT INTO bailleur (id, nom_complet, telephone_retrait, operateur_retrait, type_piece, numero_piece,
                    adresse, statut, motif_decision, soumis_le, decide_le, decide_par)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(b.id(), i.nomComplet(), i.telephoneRetrait(), i.operateurRetrait().name(), i.typePiece().name(),
                        i.numeroPiece(), i.adresse(), b.etat().name(), b.motifDecision(), ts(b.soumisLe()),
                        ts(b.decideLe()), b.decidePar())
                .update();
    }

    @Override
    public void mettreAJour(Bailleur b) {
        IdentiteBailleur i = b.identite();
        int lignes = jdbc.sql("""
                UPDATE bailleur SET nom_complet = ?, telephone_retrait = ?, operateur_retrait = ?, type_piece = ?,
                    numero_piece = ?, adresse = ?, statut = ?, motif_decision = ?, soumis_le = ?, decide_le = ?,
                    decide_par = ?, modifie_le = now(), version = version + 1
                WHERE id = ? AND version = ?""")
                .params(i.nomComplet(), i.telephoneRetrait(), i.operateurRetrait().name(), i.typePiece().name(),
                        i.numeroPiece(), i.adresse(), b.etat().name(), b.motifDecision(), ts(b.soumisLe()),
                        ts(b.decideLe()), b.decidePar(), b.id(), b.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("Le compte a été modifié entre-temps. Rechargez la page.");
        }
    }

    @Override
    public List<Bailleur> lister(EtatBailleur statut, int page, int taille) {
        return jdbc.sql("""
                SELECT * FROM bailleur WHERE (CAST(? AS VARCHAR) IS NULL OR statut = ?)
                ORDER BY soumis_le, id LIMIT ? OFFSET ?""")
                .params(nom(statut), nom(statut), taille, (long) page * taille)
                .query(DepotBailleursJdbc::lire).list();
    }

    @Override
    public long compter(EtatBailleur statut) {
        return jdbc.sql("SELECT count(*) FROM bailleur WHERE (CAST(? AS VARCHAR) IS NULL OR statut = ?)")
                .params(nom(statut), nom(statut)).query(Long.class).single();
    }

    @Override
    public Map<EtatBailleur, Long> compterParStatut() {
        Map<EtatBailleur, Long> resultat = new EnumMap<>(EtatBailleur.class);
        for (EtatBailleur etat : EtatBailleur.values()) {
            resultat.put(etat, 0L);
        }
        jdbc.sql("SELECT statut, count(*) AS n FROM bailleur GROUP BY statut")
                .query((rs, n) -> Map.entry(EtatBailleur.valueOf(rs.getString("statut")), rs.getLong("n")))
                .list().forEach(e -> resultat.put(e.getKey(), e.getValue()));
        return resultat;
    }

    @Override
    public void ajouterPiece(PieceJustificative p) {
        jdbc.sql("""
                INSERT INTO piece_justificative (id, bailleur_id, nature, cle_objet, type_mime, taille_octets, deposee_le)
                VALUES (?, ?, ?, ?, ?, ?, ?)""")
                .params(p.id(), p.bailleurId(), p.nature().name(), p.cleObjet(), p.typeMime(), p.tailleOctets(),
                        ts(p.deposeeLe()))
                .update();
    }

    @Override
    public List<PieceJustificative> pieces(UUID bailleurId) {
        return jdbc.sql("SELECT * FROM piece_justificative WHERE bailleur_id = ? ORDER BY deposee_le DESC, nature")
                .param(bailleurId)
                .query((rs, n) -> new PieceJustificative(rs.getObject("id", UUID.class),
                        rs.getObject("bailleur_id", UUID.class), NaturePiece.valueOf(rs.getString("nature")),
                        rs.getString("cle_objet"), rs.getString("type_mime"), rs.getLong("taille_octets"),
                        instant(rs, "deposee_le")))
                .list();
    }

    private static Bailleur lire(ResultSet rs, int ligne) throws SQLException {
        IdentiteBailleur identite = new IdentiteBailleur(rs.getString("nom_complet"), rs.getString("telephone_retrait"),
                Operateur.valueOf(rs.getString("operateur_retrait")), TypePiece.valueOf(rs.getString("type_piece")),
                rs.getString("numero_piece"), rs.getString("adresse"));
        return new Bailleur(rs.getObject("id", UUID.class), identite, EtatBailleur.valueOf(rs.getString("statut")),
                rs.getString("motif_decision"), instant(rs, "soumis_le"), instant(rs, "decide_le"),
                rs.getObject("decide_par", UUID.class), rs.getLong("version"));
    }

    private static String nom(EtatBailleur etat) {
        return etat == null ? null : etat.name();
    }

    static Timestamp ts(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    static Instant instant(ResultSet rs, String colonne) throws SQLException {
        Timestamp t = rs.getTimestamp(colonne);
        return t == null ? null : t.toInstant();
    }
}
