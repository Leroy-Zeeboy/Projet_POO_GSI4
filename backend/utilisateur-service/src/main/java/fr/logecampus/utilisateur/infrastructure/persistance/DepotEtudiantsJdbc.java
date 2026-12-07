package fr.logecampus.utilisateur.infrastructure.persistance;

import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.instant;
import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.ts;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.commun.argent.MontantFcfa;
import fr.logecampus.utilisateur.domaine.commun.ConflitException;
import fr.logecampus.utilisateur.domaine.etudiant.Campus;
import fr.logecampus.utilisateur.domaine.etudiant.EtatInscription;
import fr.logecampus.utilisateur.domaine.etudiant.Etudiant;
import fr.logecampus.utilisateur.domaine.etudiant.TypeLogement;
import fr.logecampus.utilisateur.domaine.port.DepotEtudiants;

@Repository
class DepotEtudiantsJdbc implements DepotEtudiants {

    private final JdbcClient jdbc;

    DepotEtudiantsJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Etudiant> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM etudiant WHERE id = ?").param(id).query(DepotEtudiantsJdbc::lire).optional();
    }

    @Override
    public void creer(Etudiant e) {
        jdbc.sql("""
                INSERT INTO etudiant (id, nom_complet, campus, type_logement_prefere, budget_max_fcfa,
                    statut_inscription, recu_numero, inscrit_le)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (id) DO NOTHING""")
                .params(e.id(), e.nomComplet(), nom(e.campus()), nom(e.typeLogementPrefere()), montant(e.budgetMax()),
                        e.etat().name(), e.recuNumero(), ts(e.inscritLe()))
                .update();
    }

    @Override
    public void mettreAJour(Etudiant e) {
        int lignes = jdbc.sql("""
                UPDATE etudiant SET nom_complet = ?, campus = ?, type_logement_prefere = ?, budget_max_fcfa = ?,
                    statut_inscription = ?, recu_numero = ?, inscrit_le = ?, modifie_le = now(), version = version + 1
                WHERE id = ? AND version = ?""")
                .params(e.nomComplet(), nom(e.campus()), nom(e.typeLogementPrefere()), montant(e.budgetMax()),
                        e.etat().name(), e.recuNumero(), ts(e.inscritLe()), e.id(), e.version())
                .update();
        if (lignes == 0) {
            throw new ConflitException("Le profil a été modifié entre-temps. Rechargez la page.");
        }
    }

    @Override
    public Map<EtatInscription, Long> compterParStatut() {
        Map<EtatInscription, Long> resultat = new EnumMap<>(EtatInscription.class);
        for (EtatInscription etat : EtatInscription.values()) {
            resultat.put(etat, 0L);
        }
        jdbc.sql("SELECT statut_inscription, count(*) AS n FROM etudiant GROUP BY statut_inscription")
                .query((rs, n) -> Map.entry(EtatInscription.valueOf(rs.getString(1)), rs.getLong(2)))
                .list().forEach(e -> resultat.put(e.getKey(), e.getValue()));
        return resultat;
    }

    private static Etudiant lire(ResultSet rs, int ligne) throws SQLException {
        String campus = rs.getString("campus");
        String type = rs.getString("type_logement_prefere");
        long budget = rs.getLong("budget_max_fcfa");
        MontantFcfa budgetMax = rs.wasNull() ? null : MontantFcfa.de(budget);
        return new Etudiant(rs.getObject("id", UUID.class), rs.getString("nom_complet"),
                campus == null ? null : Campus.valueOf(campus), type == null ? null : TypeLogement.valueOf(type),
                budgetMax, EtatInscription.valueOf(rs.getString("statut_inscription")), rs.getString("recu_numero"),
                instant(rs, "inscrit_le"), rs.getLong("version"));
    }

    private static String nom(Enum<?> valeur) {
        return valeur == null ? null : valeur.name();
    }

    private static Long montant(MontantFcfa montant) {
        return montant == null ? null : montant.valeur();
    }
}
