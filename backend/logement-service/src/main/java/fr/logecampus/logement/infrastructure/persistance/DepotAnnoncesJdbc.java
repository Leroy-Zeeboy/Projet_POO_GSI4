package fr.logecampus.logement.infrastructure.persistance;

import static fr.logecampus.logement.infrastructure.persistance.Jdbc.instant;
import static fr.logecampus.logement.infrastructure.persistance.Jdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.logement.domaine.annonce.Annonce;
import fr.logecampus.logement.domaine.annonce.Campus;
import fr.logecampus.logement.domaine.annonce.Caracteristiques;
import fr.logecampus.logement.domaine.annonce.Equipement;
import fr.logecampus.logement.domaine.annonce.EtatAnnonce;
import fr.logecampus.logement.domaine.annonce.Photo;
import fr.logecampus.logement.domaine.annonce.Position;
import fr.logecampus.logement.domaine.annonce.TypeLogement;
import fr.logecampus.logement.domaine.commun.ConflitException;
import fr.logecampus.logement.domaine.port.DepotAnnonces;

@Repository
class DepotAnnoncesJdbc implements DepotAnnonces {

    private static final String SELECTION = """
            SELECT l.*, ST_Y(l.position::geometry) AS latitude, ST_X(l.position::geometry) AS longitude
            FROM logement l""";

    private final JdbcClient jdbc;

    DepotAnnoncesJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Annonce> trouver(UUID id) {
        return jdbc.sql(SELECTION + " WHERE l.id = ?").param(id).query(this::lire).optional();
    }

    @Override
    public void creer(Annonce a) {
        Caracteristiques c = a.caracteristiques();
        jdbc.sql("""
                INSERT INTO logement (id, bailleur_id, titre, type, campus, adresse, distance_minutes, nombre_pieces,
                    loyer_mensuel_fcfa, caution_fcfa, places_total, places_restantes, visite_disponible, position,
                    statut, cree_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?,
                    CASE WHEN CAST(? AS DOUBLE PRECISION) IS NULL THEN NULL
                         ELSE ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography END,
                    ?, ?)""")
                .params(a.id(), a.bailleurId(), c.titre(), c.type().name(), c.campus().name(), c.adresse(),
                        c.distanceMinutes(), c.nombrePieces(), c.loyerMensuel().valeur(), caution(c),
                        c.placesTotal(), a.placesRestantes(), c.visiteDisponible(), longitude(c), longitude(c),
                        latitude(c), a.etat().name(), ts(a.creeLe()))
                .update();
        enregistrerEquipements(a.id(), c.equipements());
    }

    @Override
    public void mettreAJour(Annonce a) {
        Caracteristiques c = a.caracteristiques();
        int lignes = jdbc.sql("""
                UPDATE logement SET titre = ?, type = ?, campus = ?, adresse = ?, distance_minutes = ?,
                    nombre_pieces = ?, loyer_mensuel_fcfa = ?, caution_fcfa = ?, places_total = ?,
                    places_restantes = ?, visite_disponible = ?,
                    position = CASE WHEN CAST(? AS DOUBLE PRECISION) IS NULL THEN NULL
                         ELSE ST_SetSRID(ST_MakePoint(?, ?), 4326)::geography END,
                    statut = ?, modifie_le = now(), version = version + 1
                WHERE id = ? AND version = ?""")
                .params(c.titre(), c.type().name(), c.campus().name(), c.adresse(), c.distanceMinutes(),
                        c.nombrePieces(), c.loyerMensuel().valeur(), caution(c), c.placesTotal(), a.placesRestantes(),
                        c.visiteDisponible(), longitude(c), longitude(c), latitude(c), a.etat().name(), a.id(),
                        a.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("L'annonce a été modifiée entre-temps. Rechargez la page.");
        }
        jdbc.sql("DELETE FROM logement_equipement WHERE logement_id = ?").param(a.id()).update();
        enregistrerEquipements(a.id(), c.equipements());
    }

    @Override
    public List<Annonce> duBailleur(UUID bailleurId, EtatAnnonce statut) {
        String filtre = statut == null ? "" : " AND l.statut = '" + statut.name() + "'";
        return jdbc.sql(SELECTION + " WHERE l.bailleur_id = ?" + filtre + " ORDER BY l.cree_le DESC")
                .param(bailleurId).query(this::lire).list();
    }

    @Override
    public List<Annonce> parIdentifiants(List<UUID> ids) {
        if (ids.isEmpty()) {
            return List.of();
        }
        return jdbc.sql(SELECTION + " WHERE l.id IN (:ids) ORDER BY l.cree_le DESC").param("ids", ids)
                .query(this::lire).list();
    }

    @Override
    public List<Photo> photos(UUID logementId) {
        return jdbc.sql("SELECT * FROM photo WHERE logement_id = ? ORDER BY ordre").param(logementId)
                .query(DepotAnnoncesJdbc::photo).list();
    }

    @Override
    public void ajouterPhoto(Photo p) {
        jdbc.sql("""
                INSERT INTO photo (id, logement_id, ordre, cle_originale, cle_vignette, cle_moyenne, type_mime,
                    taille_octets, deposee_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""")
                .params(p.id(), p.logementId(), p.ordre(), p.cleOriginale(), p.cleVignette(), p.cleMoyenne(),
                        p.typeMime(), p.tailleOctets(), ts(p.deposeeLe()))
                .update();
    }

    @Override
    public void supprimerPhoto(UUID photoId) {
        jdbc.sql("DELETE FROM photo WHERE id = ?").param(photoId).update();
    }

    @Override
    public Optional<Photo> photo(UUID photoId) {
        return jdbc.sql("SELECT * FROM photo WHERE id = ?").param(photoId).query(DepotAnnoncesJdbc::photo).optional();
    }

    @Override
    public void enregistrerTailles(UUID photoId, String cleVignette, String cleMoyenne) {
        jdbc.sql("UPDATE photo SET cle_vignette = ?, cle_moyenne = ? WHERE id = ?")
                .params(cleVignette, cleMoyenne, photoId).update();
    }

    @Override
    public Map<EtatAnnonce, Long> compterParStatut() {
        Map<EtatAnnonce, Long> resultat = new EnumMap<>(EtatAnnonce.class);
        for (EtatAnnonce etat : EtatAnnonce.values()) {
            resultat.put(etat, 0L);
        }
        jdbc.sql("SELECT statut, count(*) FROM logement GROUP BY statut")
                .query((rs, n) -> Map.entry(EtatAnnonce.valueOf(rs.getString(1)), rs.getLong(2)))
                .list().forEach(e -> resultat.put(e.getKey(), e.getValue()));
        return resultat;
    }

    @Override
    public Map<Campus, Long> loyerMoyenParCampus() {
        Map<Campus, Long> resultat = new EnumMap<>(Campus.class);
        jdbc.sql("""
                SELECT campus, ROUND(AVG(loyer_mensuel_fcfa))::BIGINT FROM logement
                WHERE statut <> 'ARCHIVEE' GROUP BY campus""")
                .query((rs, n) -> Map.entry(Campus.valueOf(rs.getString(1)), rs.getLong(2)))
                .list().forEach(e -> resultat.put(e.getKey(), e.getValue()));
        return resultat;
    }

    private void enregistrerEquipements(UUID logementId, Set<Equipement> equipements) {
        for (Equipement equipement : equipements) {
            jdbc.sql("INSERT INTO logement_equipement (logement_id, equipement) VALUES (?, ?)")
                    .params(logementId, equipement.name()).update();
        }
    }

    private Annonce lire(ResultSet rs, int ligne) throws SQLException {
        UUID id = rs.getObject("id", UUID.class);
        long caution = rs.getLong("caution_fcfa");
        MontantFcfa montantCaution = rs.wasNull() ? null : MontantFcfa.de(caution);
        double latitude = rs.getDouble("latitude");
        Position position = rs.wasNull() ? null : new Position(latitude, rs.getDouble("longitude"));
        Caracteristiques c = new Caracteristiques(rs.getString("titre"), TypeLogement.valueOf(rs.getString("type")),
                Campus.valueOf(rs.getString("campus")), rs.getString("adresse"), rs.getInt("distance_minutes"),
                rs.getInt("nombre_pieces"), MontantFcfa.de(rs.getLong("loyer_mensuel_fcfa")), montantCaution,
                rs.getInt("places_total"), rs.getBoolean("visite_disponible"), equipements(id), position);
        return new Annonce(id, rs.getObject("bailleur_id", UUID.class), c, rs.getInt("places_restantes"),
                EtatAnnonce.valueOf(rs.getString("statut")), instant(rs, "cree_le"), rs.getLong("version"));
    }

    private Set<Equipement> equipements(UUID logementId) {
        List<String> codes = jdbc.sql("SELECT equipement FROM logement_equipement WHERE logement_id = ?")
                .param(logementId).query(String.class).list();
        Set<Equipement> resultat = EnumSet.noneOf(Equipement.class);
        codes.forEach(code -> resultat.add(Equipement.valueOf(code)));
        return resultat;
    }

    private static Photo photo(ResultSet rs, int ligne) throws SQLException {
        return new Photo(rs.getObject("id", UUID.class), rs.getObject("logement_id", UUID.class), rs.getInt("ordre"),
                rs.getString("cle_originale"), rs.getString("cle_vignette"), rs.getString("cle_moyenne"),
                rs.getString("type_mime"), rs.getLong("taille_octets"), instant(rs, "deposee_le"));
    }

    private static Long caution(Caracteristiques c) {
        return c.caution() == null ? null : c.caution().valeur();
    }

    private static Double latitude(Caracteristiques c) {
        return c.position() == null ? null : c.position().latitude();
    }

    private static Double longitude(Caracteristiques c) {
        return c.position() == null ? null : c.position().longitude();
    }
}
