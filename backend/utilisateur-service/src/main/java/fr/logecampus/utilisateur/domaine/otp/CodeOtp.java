package fr.logecampus.utilisateur.domaine.otp;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

/**
 * Code à usage unique (EF-04, EF-34). Seul le haché est conservé ; durée de vie et nombre d'essais
 * viennent de la configuration. Un code ne sert qu'une fois.
 */
public class CodeOtp {

    private final UUID id;
    private final UUID utilisateurId;
    private final FinaliteOtp finalite;
    private final UUID referenceObjet;
    private final String codeHache;
    private int essaisRestants;
    private final Instant expireLe;
    private Instant consommeLe;

    public CodeOtp(UUID id, UUID utilisateurId, FinaliteOtp finalite, UUID referenceObjet, String codeHache,
            int essaisRestants, Instant expireLe, Instant consommeLe) {
        this.id = Objects.requireNonNull(id);
        this.utilisateurId = Objects.requireNonNull(utilisateurId);
        this.finalite = Objects.requireNonNull(finalite);
        this.referenceObjet = referenceObjet;
        this.codeHache = Objects.requireNonNull(codeHache);
        this.essaisRestants = essaisRestants;
        this.expireLe = Objects.requireNonNull(expireLe);
        this.consommeLe = consommeLe;
    }

    public static CodeOtp emettre(UUID id, UUID utilisateurId, FinaliteOtp finalite, UUID referenceObjet, String code,
            int essais, Instant expireLe) {
        if (finalite == FinaliteOtp.SIGNATURE_BAIL && referenceObjet == null) {
            throw new IllegalArgumentException("La signature d'un bail exige la référence du bail.");
        }
        return new CodeOtp(id, utilisateurId, finalite, referenceObjet, hacher(id, code), essais, expireLe, null);
    }

    /**
     * Vérifie le code pour cet utilisateur et cet objet, puis le consomme.
     * Un code faux décompte un essai (l'appelant doit enregistrer l'état même en cas d'échec).
     */
    public Instant verifier(String code, UUID utilisateur, FinaliteOtp finaliteAttendue, UUID objetAttendu,
            Instant maintenant) {
        if (consommeLe != null) {
            throw new OtpExpireException("Ce code a déjà été utilisé.");
        }
        if (!maintenant.isBefore(expireLe)) {
            throw new OtpExpireException("Ce code a expiré. Demandez un nouveau code.");
        }
        if (essaisRestants <= 0) {
            throw new OtpExpireException("Nombre d'essais épuisé. Demandez un nouveau code.");
        }
        boolean correspond = utilisateurId.equals(utilisateur) && finalite == finaliteAttendue
                && Objects.equals(referenceObjet, objetAttendu);
        if (!correspond || !MessageDigest.isEqual(
                codeHache.getBytes(StandardCharsets.UTF_8), hacher(id, code).getBytes(StandardCharsets.UTF_8))) {
            essaisRestants--;
            throw new OtpIncorrectException("Code incorrect.", essaisRestants);
        }
        consommeLe = maintenant;
        return maintenant;
    }

    static String hacher(UUID id, String code) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest((id + ":" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public UUID id() {
        return id;
    }

    public UUID utilisateurId() {
        return utilisateurId;
    }

    public FinaliteOtp finalite() {
        return finalite;
    }

    public UUID referenceObjet() {
        return referenceObjet;
    }

    public String codeHache() {
        return codeHache;
    }

    public int essaisRestants() {
        return essaisRestants;
    }

    public Instant expireLe() {
        return expireLe;
    }

    public Instant consommeLe() {
        return consommeLe;
    }
}
