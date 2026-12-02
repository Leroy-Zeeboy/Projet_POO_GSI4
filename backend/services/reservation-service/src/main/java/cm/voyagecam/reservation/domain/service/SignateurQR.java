package cm.voyagecam.reservation.domain.service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

public class SignateurQR {
    private static final String ALGO = "HmacSHA256";

    public String signer(UUID billetId, UUID departId, String secret) {
        String data = billetId + "|" + departId;
        String sig = hmac(data, secret);
        return data + "|" + sig;
    }

    public boolean verifier(String qrCode, String secret) {
        if (qrCode == null) return false;
        String[] parts = qrCode.split("\\|");
        if (parts.length != 3) return false;
        String attendu = hmac(parts[0] + "|" + parts[1], secret);
        return MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8));
    }

    private String hmac(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(ALGO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGO));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        } catch (Exception e) {
            throw new IllegalStateException("Erreur signature HMAC", e);
        }
    }
}
