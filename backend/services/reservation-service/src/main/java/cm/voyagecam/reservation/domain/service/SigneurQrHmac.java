package cm.voyagecam.reservation.domain.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

@Component
public class SigneurQrHmac {

    private final byte[] secret;

    public SigneurQrHmac(@Value("${voyagecam.qr.hmac-secret:voyagecam-dev-hmac-secret-2026}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
    }

    public String genererContenuSigne(UUID billetId, UUID departId, int siegeNumero) {
        String payload = billetId + "|" + departId + "|" + siegeNumero;
        return payload + "|" + calculerHmac(payload);
    }

    public boolean verifier(String contenu) {
        if (contenu == null) return false;
        String[] parts = contenu.split("\\|");
        if (parts.length != 4) return false;
        String payload = parts[0] + "|" + parts[1] + "|" + parts[2];
        byte[] attendu = calculerHmac(payload).getBytes(StandardCharsets.UTF_8);
        byte[] recu = parts[3].getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(attendu, recu);
    }

    private String calculerHmac(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] raw = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Erreur HMAC", e);
        }
    }
}
