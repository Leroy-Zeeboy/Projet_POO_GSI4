package fr.logecampus.notification.domaine;

/** Masque numéros et adresses avant toute journalisation (AGENTS.md, section 10). */
public final class Masquage {

    private Masquage() {
    }

    /** Ne garde que les deux derniers chiffres : « ******12 ». */
    public static String numero(String numero) {
        if (numero == null || numero.isBlank()) {
            return "(aucun)";
        }
        String chiffres = numero.replaceAll("\\D", "");
        if (chiffres.length() <= 2) {
            return "**";
        }
        return "*".repeat(chiffres.length() - 2) + chiffres.substring(chiffres.length() - 2);
    }

    /** « a***@domaine ». */
    public static String email(String email) {
        if (email == null || email.isBlank()) {
            return "(aucun)";
        }
        int arobase = email.indexOf('@');
        if (arobase <= 0) {
            return "***";
        }
        return email.charAt(0) + "***" + email.substring(arobase);
    }
}
