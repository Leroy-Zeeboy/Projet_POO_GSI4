package fr.logecampus.notification.domaine;

import java.time.Instant;
import java.util.Map;
import java.util.Objects;

/**
 * EF-24 : alerte d'un étudiant sur les nouvelles annonces. Chaque critère renseigné doit correspondre ;
 * un critère absent ne filtre pas. Montants en FCFA entiers.
 */
public record Alerte(String id, String etudiantId, String campus, String type, Long loyerMaxFcfa, Instant creeLe) {

    public static final long LOYER_MINIMUM = 1000;

    public Alerte {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(etudiantId, "etudiantId");
        Objects.requireNonNull(creeLe, "creeLe");
        if (campus == null && type == null && loyerMaxFcfa == null) {
            throw new IllegalArgumentException("Une alerte précise au moins un campus, un type ou un loyer maximal.");
        }
        if (loyerMaxFcfa != null && loyerMaxFcfa < LOYER_MINIMUM) {
            throw new IllegalArgumentException("Le loyer maximal est d'au moins 1 000 FCFA.");
        }
    }

    public static Alerte creer(String id, String etudiantId, String campus, String type, Long loyerMaxFcfa,
            Instant maintenant) {
        return new Alerte(id, etudiantId, vide(campus), vide(type), loyerMaxFcfa, maintenant);
    }

    /** Payload d'annonce.publiee (documentation/evenements.md). */
    public boolean correspond(Map<String, Object> annonce) {
        if (campus != null && !campus.equals(annonce.get("campus"))) {
            return false;
        }
        if (type != null && !type.equals(annonce.get("type"))) {
            return false;
        }
        if (loyerMaxFcfa != null) {
            return annonce.get("loyerMensuelFcfa") instanceof Number loyer && loyer.longValue() <= loyerMaxFcfa;
        }
        return true;
    }

    private static String vide(String valeur) {
        return valeur == null || valeur.isBlank() ? null : valeur;
    }
}
