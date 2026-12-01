package cm.voyagecam.embarquement.domain.service;

import cm.voyagecam.common.BusinessException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.UUID;

public class VerificateurQrHmac {
    private static final String ALGO = "HmacSHA256";

    public UUID verifierEtExtraireBilletId(String qrCode, UUID departAttendu, String secret) {
        if (qrCode == null) throw new BusinessException(400, "QR_INVALIDE", "QR code manquant");
        String[] parts = qrCode.split("\\|");
        if (parts.length != 3) throw new BusinessException(400, "QR_INVALIDE", "Format QR invalide");

        String attendu = hmac(parts[0] + "|" + parts[1], secret);
        if (!MessageDigest.isEqual(attendu.getBytes(StandardCharsets.UTF_8), parts[2].getBytes(StandardCharsets.UTF_8))) {
            throw new BusinessException(400, "QR_INVALIDE", "Signature HMAC invalide");
        }
        try {
            UUID billetId = UUID.fromString(parts[0]);
            UUID departId = UUID.fromString(parts[1]);
            if (!departId.equals(departAttendu)) {
                throw new BusinessException(409, "BILLET_MAUVAIS_DEPART", "Ce billet correspond à un autre départ");
            }
            return billetId;
        } catch (IllegalArgumentException e) {
            throw new BusinessException(400, "QR_INVALIDE", "Identifiants QR invalides");
        }
    }

    public String signerPourTest(UUID billetId, UUID departId, String secret) {
        String data = billetId + "|" + departId;
        return data + "|" + hmac(data, secret);
    }

    private String hmac(String data, String secret) {
        try {
            Mac mac = Mac.getInstance(ALGO);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), ALGO));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Erreur HMAC", e);
        }
    }
}
