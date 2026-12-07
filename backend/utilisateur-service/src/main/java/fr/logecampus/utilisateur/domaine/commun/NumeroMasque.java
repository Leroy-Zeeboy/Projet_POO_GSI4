package fr.logecampus.utilisateur.domaine.commun;

/** Masque un numéro de téléphone : seuls les 2 premiers et les 2 derniers chiffres restent visibles (RG-02, EF-41). */
public final class NumeroMasque {

    private NumeroMasque() {
    }

    public static String masquer(String numero) {
        if (numero == null || numero.isBlank()) {
            return "";
        }
        String chiffres = numero.replaceAll("\\D", "");
        if (chiffres.startsWith("237") && chiffres.length() == 12) {
            chiffres = chiffres.substring(3);
        }
        if (chiffres.length() <= 4) {
            return "•".repeat(chiffres.length());
        }
        return chiffres.substring(0, 2) + "•".repeat(chiffres.length() - 4) + chiffres.substring(chiffres.length() - 2);
    }
}
