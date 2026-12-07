package fr.logecampus.paiement.infrastructure.persistance;

import static fr.logecampus.paiement.infrastructure.persistance.Lignes.montant;
import static fr.logecampus.paiement.infrastructure.persistance.Lignes.uuid;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.paiement.domaine.DecompteCaution;

@Repository
public class DecompteRepository {

    public record DecompteEnregistre(UUID bailId, DecompteCaution decompte, String statut, LocalDate dateSortie,
            LocalDate dateLimiteVersement) {
    }

    private final JdbcClient jdbc;

    public DecompteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Vrai si le décompte est nouveau (un bail.termine rejoué ne recalcule rien). */
    public boolean enregistrer(UUID bailId, DecompteCaution d, LocalDate dateSortie, LocalDate dateLimite) {
        return jdbc.sql("""
                INSERT INTO decompte_caution (bail_id, caution_fcfa, degradations_fcfa, loyers_impayes_fcfa,
                    montant_restitue_fcfa, statut, date_sortie, date_limite_versement)
                VALUES (:b, :c, :d, :i, :r, 'CALCULE', :sortie, :limite) ON CONFLICT DO NOTHING
                """)
                .param("b", bailId).param("c", d.caution().valeur()).param("d", d.degradations().valeur())
                .param("i", d.loyersImpayes().valeur()).param("r", d.montantRestitue().valeur())
                .param("sortie", dateSortie).param("limite", dateLimite)
                .update() == 1;
    }

    public void marquerVerse(UUID bailId) {
        jdbc.sql("UPDATE decompte_caution SET statut = 'VERSE' WHERE bail_id = :b").param("b", bailId).update();
    }

    public Optional<DecompteEnregistre> lire(UUID bailId) {
        return jdbc.sql("SELECT * FROM decompte_caution WHERE bail_id = :b").param("b", bailId)
                .query((rs, i) -> new DecompteEnregistre(uuid(rs, "bail_id"),
                        new DecompteCaution(montant(rs, "caution_fcfa"), montant(rs, "degradations_fcfa"),
                                montant(rs, "loyers_impayes_fcfa"), montant(rs, "montant_restitue_fcfa")),
                        rs.getString("statut"), rs.getObject("date_sortie", LocalDate.class),
                        rs.getObject("date_limite_versement", LocalDate.class)))
                .optional();
    }
}
