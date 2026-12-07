package fr.logecampus.utilisateur.application;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.logecampus.utilisateur.domaine.bailleur.Bailleur;
import fr.logecampus.utilisateur.domaine.commun.RessourceIntrouvableException;
import fr.logecampus.utilisateur.domaine.otp.CanalOtp;
import fr.logecampus.utilisateur.domaine.otp.CodeOtp;
import fr.logecampus.utilisateur.domaine.otp.FinaliteOtp;
import fr.logecampus.utilisateur.domaine.otp.OtpIncorrectException;
import fr.logecampus.utilisateur.domaine.port.DepotBailleurs;
import fr.logecampus.utilisateur.domaine.port.DepotOtp;
import fr.logecampus.utilisateur.domaine.port.EnvoiOtp;

/** Codes à usage unique envoyés par SMS et par e-mail (EF-04, EF-34). */
@Service
public class ServiceOtp {

    private final SecureRandom aleatoire = new SecureRandom();
    private final DepotOtp depot;
    private final DepotBailleurs bailleurs;
    private final EnvoiOtp envoi;
    private final Clock horloge;
    private final Duration dureeDeVie;
    private final int essais;

    public ServiceOtp(DepotOtp depot, DepotBailleurs bailleurs, EnvoiOtp envoi, Clock horloge,
            @Value("${logecampus.otp.duree-de-vie:PT5M}") Duration dureeDeVie,
            @Value("${logecampus.otp.essais:3}") int essais) {
        this.depot = depot;
        this.bailleurs = bailleurs;
        this.envoi = envoi;
        this.horloge = horloge;
        this.dureeDeVie = dureeDeVie;
        this.essais = essais;
    }

    /**
     * Le téléphone et l'e-mail viennent du jeton Keycloak ; à défaut de téléphone, celui d'inscription
     * du bailleur est utilisé, sans jamais quitter le service (RG-02).
     */
    @Transactional
    public OtpEnvoye demander(UUID utilisateurId, FinaliteOtp finalite, UUID referenceObjet, String telephoneJeton,
            String emailJeton) {
        String telephone = telephoneJeton;
        if (telephone == null || telephone.isBlank()) {
            telephone = bailleurs.trouver(utilisateurId).map(Bailleur::identite)
                    .map(identite -> identite.telephoneRetrait()).orElse(null);
        }
        if ((telephone == null || telephone.isBlank()) && (emailJeton == null || emailJeton.isBlank())) {
            throw new IllegalArgumentException("Aucun téléphone ni e-mail connu pour envoyer le code.");
        }
        String code = "%06d".formatted(aleatoire.nextInt(1_000_000));
        Instant expireLe = horloge.instant().plus(dureeDeVie);
        CodeOtp otp = CodeOtp.emettre(UUID.randomUUID(), utilisateurId, finalite, referenceObjet, code, essais, expireLe);
        depot.creer(otp);
        Set<CanalOtp> canaux = envoi.envoyer(telephone, emailJeton, code, finalite, expireLe);
        return new OtpEnvoye(otp.id(), expireLe, canaux);
    }

    /** Vérification par l'utilisateur lui-même : finalité et objet sont ceux du code. */
    @Transactional(noRollbackFor = OtpIncorrectException.class)
    public Instant verifier(UUID otpId, String code, UUID utilisateurId) {
        CodeOtp otp = trouver(otpId);
        if (!otp.utilisateurId().equals(utilisateurId)) {
            throw new RessourceIntrouvableException("Code introuvable.");
        }
        return verifierEtEnregistrer(otp, code, utilisateurId, otp.finalite(), otp.referenceObjet());
    }

    /** Vérification pour un autre service (signature du bail) : l'objet attendu est imposé. */
    @Transactional(noRollbackFor = OtpIncorrectException.class)
    public Instant consommer(UUID otpId, String code, UUID utilisateurId, FinaliteOtp finalite, UUID referenceObjet) {
        return verifierEtEnregistrer(trouver(otpId), code, utilisateurId, finalite, referenceObjet);
    }

    private Instant verifierEtEnregistrer(CodeOtp otp, String code, UUID utilisateurId, FinaliteOtp finalite,
            UUID referenceObjet) {
        try {
            return otp.verifier(code, utilisateurId, finalite, referenceObjet, horloge.instant());
        } finally {
            depot.mettreAJour(otp);
        }
    }

    private CodeOtp trouver(UUID otpId) {
        return depot.trouver(otpId).orElseThrow(() -> new RessourceIntrouvableException("Code introuvable."));
    }

    public record OtpEnvoye(UUID otpId, Instant expireLe, Set<CanalOtp> canaux) {
    }
}
