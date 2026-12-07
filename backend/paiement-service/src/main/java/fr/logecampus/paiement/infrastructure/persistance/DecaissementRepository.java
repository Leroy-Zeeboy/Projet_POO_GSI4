package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.horodatage;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.instant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.montant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.paiement.domaine.Decaissement;
import fr.logecampus.paiement.domaine.NatureDecaissement;
import fr.logecampus.paiement.domaine.Operateur;
import fr.logecampus.paiement.domaine.StatutDecaissement;

@Repository
public class DecaissementRepository {

    private final JdbcClient jdbc;

    public DecaissementRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Sérialise les décaissements : deux retraits simultanés ne peuvent pas dépenser le même solde (RG-10). */
    public void verrouillerDecaissements() {
        jdbc.sql("SELECT pg_advisory_xact_lock(4242)").query((rs, i) -> 1).list();
    }

    public void inserer(Decaissement d) {
        jdbc.sql("""
                INSERT INTO decaissement (id, nature, statut, beneficiaire_id, bailleur_id, logement_id, bail_id,
                    paiement_id, montant_fcfa, operateur, numero, cle_idempotence, demande_le)
                VALUES (:id, :nature, :statut, :benef, :bailleur, :logement, :bail, :paiement, :montant, :operateur,
                    :numero, :cle, :le)
                """)
                .param("id", d.id()).param("nature", d.nature().name()).param("statut", d.statut().name())
                .param("benef", d.beneficiaireId()).param("bailleur", d.bailleurId()).param("logement", d.logementId())
                .param("bail", d.bailId()).param("paiement", d.paiementId()).param("montant", d.montant().valeur())
                .param("operateur", d.operateur().name()).param("numero", d.numero()).param("cle", d.cleIdempotence())
                .param("le", horodatage(d.demandeLe()))
                .update();
    }

    public void enregistrerResultat(Decaissement d) {
        jdbc.sql("""
                UPDATE decaissement SET statut = :statut, reference_operateur = :ref, motif_echec = :motif,
                    traite_le = :traite WHERE id = :id
                """)
                .param("statut", d.statut().name()).param("ref", d.referenceOperateur()).param("motif", d.motifEchec())
                .param("traite", horodatage(d.traiteLe())).param("id", d.id())
                .update();
    }

    public Optional<Decaissement> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM decaissement WHERE id = :id").param("id", id).query(this::lire).optional();
    }

    public Optional<Decaissement> trouverPourMiseAJour(UUID id) {
        return jdbc.sql("SELECT * FROM decaissement WHERE id = :id FOR UPDATE").param("id", id).query(this::lire).optional();
    }

    public Optional<Decaissement> parCleIdempotence(UUID beneficiaireId, UUID cle) {
        return jdbc.sql("SELECT * FROM decaissement WHERE beneficiaire_id = :b AND cle_idempotence = :c")
                .param("b", beneficiaireId).param("c", cle).query(this::lire).optional();
    }

    /** Somme des décaissements demandés et pas encore confirmés par l'opérateur. */
    public MontantFcfa enAttente() {
        return MontantFcfa.de(jdbc.sql("SELECT COALESCE(SUM(montant_fcfa), 0) FROM decaissement WHERE statut = 'EN_ATTENTE'")
                .query(Long.class).single());
    }

    public boolean remboursementEnCours(UUID paiementId) {
        return jdbc.sql("""
                SELECT EXISTS (SELECT 1 FROM decaissement WHERE paiement_id = :p
                    AND nature = 'REMBOURSEMENT_CAUTION' AND statut <> 'ECHEC')
                """).param("p", paiementId).query(Boolean.class).single();
    }

    public List<Decaissement> retraits(UUID bailleurId, int page, int taille) {
        return jdbc.sql("""
                SELECT * FROM decaissement WHERE bailleur_id = :b AND nature = 'RETRAIT'
                ORDER BY demande_le DESC LIMIT :t OFFSET :o
                """).param("b", bailleurId).param("t", taille).param("o", (long) page * taille).query(this::lire).list();
    }

    public long compterRetraits(UUID bailleurId) {
        return jdbc.sql("SELECT count(*) FROM decaissement WHERE bailleur_id = :b AND nature = 'RETRAIT'")
                .param("b", bailleurId).query(Long.class).single();
    }

    private Decaissement lire(ResultSet rs, int i) throws SQLException {
        return new Decaissement(uuid(rs, "id"), NatureDecaissement.valueOf(rs.getString("nature")),
                StatutDecaissement.valueOf(rs.getString("statut")), uuid(rs, "beneficiaire_id"),
                uuid(rs, "bailleur_id"), uuid(rs, "logement_id"), uuid(rs, "bail_id"), uuid(rs, "paiement_id"),
                montant(rs, "montant_fcfa"), Operateur.valueOf(rs.getString("operateur")), rs.getString("numero"),
                rs.getString("reference_operateur"), rs.getString("motif_echec"), uuid(rs, "cle_idempotence"),
                instant(rs, "demande_le"), instant(rs, "traite_le"));
    }
}
