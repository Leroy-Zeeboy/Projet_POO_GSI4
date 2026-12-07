package fr.logecampus.paiement.infrastructure.operateur;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Component;

/** Vérification de l'en-tête X-Momo-Signature : HMAC-SHA256 du corps brut, en hexadécimal. */
@Component
public class SignatureMomo {

    private final byte[] secret;

    public SignatureMomo(ProprietesMomo proprietes) {
        this.secret = proprietes.secret().getBytes(StandardCharsets.UTF_8);
    }

    public String signer(String corps) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(corps.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Comparaison en temps constant. */
    public boolean valide(String corps, String signature) {
        if (corps == null || signature == null || signature.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(signer(corps).getBytes(StandardCharsets.UTF_8),
                signature.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
    }
}
