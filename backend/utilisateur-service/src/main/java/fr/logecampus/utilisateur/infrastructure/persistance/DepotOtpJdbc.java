package fr.logecampus.utilisateur.infrastructure.persistance;

import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.instant;
import static fr.logecampus.utilisateur.infrastructure.persistance.DepotBailleursJdbc.ts;

import java.util.Optional;
import java.util.UUID;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import fr.logecampus.utilisateur.domaine.otp.CodeOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;
import fr.logecampus.utilisateur.domaine.port.DepotOtp;

@Repository
class DepotOtpJdbc implements DepotOtp {

    private final JdbcClient jdbc;

    DepotOtpJdbc(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<CodeOtp> trouver(UUID id) {
        return jdbc.sql("SELECT * FROM code_otp WHERE id = ?").param(id)
                .query((rs, n) -> new CodeOtp(rs.getObject("id", UUID.class), rs.getObject("utilisateur_id", UUID.class),
                        FinaliteOtp.valueOf(rs.getString("finalite")), rs.getObject("reference_objet", UUID.class),
                        rs.getString("code_hache"), rs.getInt("essais_restants"), instant(rs, "expire_le"),
                        instant(rs, "consomme_le")))
                .optional();
    }

    @Override
    public void creer(CodeOtp c) {
        jdbc.sql("""
                INSERT INTO code_otp (id, utilisateur_id, finalite, reference_objet, code_hache, essais_restants, expire_le)
                VALUES (?, ?, ?, ?, ?, ?, ?)""")
                .params(c.id(), c.utilisateurId(), c.finalite().name(), c.referenceObjet(), c.codeHache(),
                        c.essaisRestants(), ts(c.expireLe()))
                .update();
    }

    @Override
    public void mettreAJour(CodeOtp c) {
        jdbc.sql("UPDATE code_otp SET essais_restants = ?, consomme_le = ? WHERE id = ?")
                .params(c.essaisRestants(), ts(c.consommeLe()), c.id())
                .update();
    }
}
