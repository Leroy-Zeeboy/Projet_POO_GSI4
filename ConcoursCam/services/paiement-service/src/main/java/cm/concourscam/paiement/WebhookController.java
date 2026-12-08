package cm.concourscam.paiement;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Réception des confirmations envoyées par les opérateurs. Route publique, protégée par signature. */
@RestController
@RequestMapping("/api/webhooks/paiements")
public class WebhookController {

    private final PaiementRepository paiements;
    private final TraitementPaiement traitement;
    private final ObjectMapper json;
    private final String secretMtn;
    private final String secretOrange;

    public WebhookController(PaiementRepository paiements, TraitementPaiement traitement, ObjectMapper json,
                             @Value("${paiement.webhook.secret-mtn-momo}") String secretMtn,
                             @Value("${paiement.webhook.secret-orange-money}") String secretOrange) {
        this.paiements = paiements;
        this.traitement = traitement;
        this.json = json;
        this.secretMtn = secretMtn;
        this.secretOrange = secretOrange;
    }

    // ---- POST /api/webhooks/paiements/{operateur} ----
    @PostMapping("/{operateur}")
    public ResponseEntity<Void> recevoir(
            @PathVariable Operateur operateur,
            @RequestHeader(value = "X-Signature", required = false) String signature,
            @RequestBody String corps) {

        // 1-2. Signature : HMAC-SHA256 du texte exact reçu, comparé en temps constant
        String secret = operateur == Operateur.MTN_MOMO ? secretMtn : secretOrange;
        String attendue = hmacHex(secret, corps);
        if (signature == null
                || !MessageDigest.isEqual(attendue.getBytes(StandardCharsets.UTF_8),
                        signature.trim().toLowerCase().getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(401, "SIGNATURE_INVALIDE", "Signature invalide",
                    "La signature du message est absente ou incorrecte.", null);
        }

        // Lecture du corps (seulement après la signature)
        Dto.ConfirmationOperateur c;
        try {
            c = json.readValue(corps, Dto.ConfirmationOperateur.class);
        } catch (JsonProcessingException e) {
            throw ApiException.requeteInvalide("VALIDATION_ECHEC", "Le corps n'est pas un JSON valide.");
        }
        new Validation()
                .requis("reference", c.reference(), 1, 100)
                .valeur("resultat", c.resultat(), Set.of("SUCCES", "ECHEC"))
                .optionnel("motif", c.motif(), 40)
                .lever();

        // 3. Retrouver le paiement : inconnu (ou autre opérateur) = 404
        Paiement p = paiements.findByReferenceOperateur(c.reference())
                .filter(x -> x.getOperateur() == operateur)
                .orElseThrow(() -> ApiException.introuvable("Aucun paiement pour cette référence."));

        // 4. Appliquer (publie paiement.confirme une seule fois) ; un doublon ne change rien
        ResultatOperateur resultat = "SUCCES".equals(c.resultat()) ? ResultatOperateur.SUCCES : ResultatOperateur.ECHEC;
        traitement.appliquer(p.getId(), resultat, c.reference(), c.motif());

        // 5. 204
        return ResponseEntity.noContent().build();
    }

    private static String hmacHex(String secret, String corps) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(corps.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC indisponible", e);
        }
    }
}
