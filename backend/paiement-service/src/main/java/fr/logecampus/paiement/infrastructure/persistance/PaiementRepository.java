package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.horodatage;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.montant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.nom;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.Paiement;
import fr.logecampus.paiement.domaine.PeriodeLoyer;
import fr.logecampus.paiement.domaine.StatutPaiement;
import fr.logecampus.paiement.domaine.TypePaiement;

@Repository
public class PaiementRepository {

    private final JdbcClient jdbc;

    public PaiementRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public void inserer(Paiement p) {
        jdbc.sql("""
                INSERT INTO paiement (id, type, statut, etudiant_id, bailleur_id, logement_id, bail_id, montant_fcfa,
                    penalite_fcfa, operateur, numero_payeur, nom_complet, periode, mois_couverts, cle_idempotence, cree_le)
                VALUES (:id, :type, :statut, :etudiant, :bailleur, :logement, :bail, :montant, :penalite, :operateur,
                    :numero, :nom, :periode, :mois, :cle, :cree)
                """)
                .param("id", p.id()).param("type", p.type().name()).param("statut", p.statut().name())
                .param("etudiant", p.etudiantId()).param("bailleur", p.bailleurId()).param("logement", p.logementId())
                .param("bail", p.bailId()).param("montant", p.montant().valeur()).param("penalite", p.penalite().valeur())
                .param("operateur", p.operateur().name()).param("numero", p.numeroPayeur()).param("nom", p.nomComplet())
                .param("periode", nom(p.periode())).param("mois", Lignes.mois(p.moisCouverts()))
                .param("cle", p.cleIdempotence()).param("cree", horodatage(p.creeLe()))
                .update();
    }

    /** Enregistre le résultat du rappel (statut, référence, quittance, motif). */
    public void enregistrerResultat(Paiement p) {
        jdbc.sql("""
                UPDATE paiement SET statut = :statut, reference_operateur = :ref, quittance_numero = :quittance,
                    motif_echec = :motif, traite_le = :traite WHERE id = :id
                """)
                .param("statut", p.statut().name()).param("ref", p.referenceOperateur())
                .param("quittance", p.quittanceNumero()).param("motif", p.motifEchec())
                .param("traite", horodatage(p.traiteLe())).param("id", p.id())
                .update();
    }

    public Optional<Paiement> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM paiement WHERE id = :id").param("id", id).query(this::lire).optional();
    }

    /** Verrouille la ligne : deux rappels simultanés sont traités l'un après l'autre. */
    public Optional<Paiement> trouverPourMiseAJour(UUID id) {
        return jdbc.sql("SELECT * FROM paiement WHERE id = :id FOR UPDATE").param("id", id).query(this::lire).optional();
    }

    public Optional<Paiement> parCleIdempotence(UUID etudiantId, UUID cle) {
        return jdbc.sql("SELECT * FROM paiement WHERE etudiant_id = :e AND cle_idempotence = :c")
                .param("e", etudiantId).param("c", cle).query(this::lire).optional();
    }

    public boolean referenceOperateurConnue(String reference) {
        return jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM paiement WHERE reference_operateur = :r)
                    OR EXISTS (SELECT 1 FROM decaissement WHERE reference_operateur = :r)
                """).param("r", reference).query(Boolean.class).single();
    }

    public Optional<Paiement> inscriptionActive(UUID etudiantId) {
        return jdbc.sql("""
                SELECT * FROM paiement WHERE etudiant_id = :e AND type = 'INSCRIPTION'
                    AND statut IN ('EN_ATTENTE', 'CONFIRME')
                """).param("e", etudiantId).query(this::lire).optional();
    }

    public Optional<Paiement> cautionActive(UUID etudiantId, UUID logementId) {
        return jdbc.sql("""
                SELECT * FROM paiement WHERE etudiant_id = :e AND logement_id = :l AND type = 'CAUTION'
                    AND statut IN ('EN_ATTENTE', 'CONFIRME')
                """).param("e", etudiantId).param("l", logementId).query(this::lire).optional();
    }

    public Optional<Paiement> cautionConfirmee(UUID etudiantId, UUID logementId) {
        return jdbc.sql("""
                SELECT * FROM paiement WHERE etudiant_id = :e AND logement_id = :l AND type = 'CAUTION'
                    AND statut = 'CONFIRME' ORDER BY cree_le DESC LIMIT 1
                """).param("e", etudiantId).param("l", logementId).query(this::lire).optional();
    }

    public List<Paiement> lister(UUID etudiantId, TypePaiement type, StatutPaiement statut, int page, int taille) {
        return jdbc.sql("""
                SELECT * FROM paiement WHERE etudiant_id = :e
                    AND (CAST(:type AS VARCHAR) IS NULL OR type = :type)
                    AND (CAST(:statut AS VARCHAR) IS NULL OR statut = :statut)
                ORDER BY cree_le DESC LIMIT :taille OFFSET :decalage
                """)
                .param("e", etudiantId).param("type", nom(type)).param("statut", nom(statut))
                .param("taille", taille).param("decalage", (long) page * taille)
                .query(this::lire).list();
    }

    public long compter(UUID etudiantId, TypePaiement type, StatutPaiement statut) {
        return jdbc.sql("""
                SELECT count(*) FROM paiement WHERE etudiant_id = :e
                    AND (CAST(:type AS VARCHAR) IS NULL OR type = :type)
                    AND (CAST(:statut AS VARCHAR) IS NULL OR statut = :statut)
                """)
                .param("e", etudiantId).param("type", nom(type)).param("statut", nom(statut))
                .query(Long.class).single();
    }

    public List<Paiement> tous(UUID etudiantId) {
        return jdbc.sql("SELECT * FROM paiement WHERE etudiant_id = :e ORDER BY cree_le DESC")
                .param("e", etudiantId).query(this::lire).list();
    }

    private Paiement lire(ResultSet rs, int ligne) throws SQLException {
        String periode = rs.getString("periode");
        return new Paiement(uuid(rs, "id"), TypePaiement.valueOf(rs.getString("type")),
                StatutPaiement.valueOf(rs.getString("statut")), uuid(rs, "etudiant_id"), uuid(rs, "bailleur_id"),
                uuid(rs, "logement_id"), uuid(rs, "bail_id"), montant(rs, "montant_fcfa"), montant(rs, "penalite_fcfa"),
                Operateur.valueOf(rs.getString("operateur")), rs.getString("numero_payeur"), rs.getString("nom_complet"),
                periode == null ? null : PeriodeLoyer.valueOf(periode), Lignes.mois(rs.getString("mois_couverts")),
                rs.getString("reference_operateur"), rs.getString("quittance_numero"), rs.getString("motif_echec"),
                uuid(rs, "cle_idempotence"), instant(rs, "cree_le"), instant(rs, "traite_le"));
    }
}
