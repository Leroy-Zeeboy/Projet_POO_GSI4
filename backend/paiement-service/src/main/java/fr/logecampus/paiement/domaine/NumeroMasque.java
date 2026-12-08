package fr.logecampus.paiement.domaine;

/** Masquage des numéros Mobile Money (RG-02, EF-41) : « 67•••••56 ». */
public final class NumeroMasque {

    private NumeroMasque() {
    }

    public static String masquer(String numero) {
        if (numero == null) {
            return null;
        }
        String local = numero.startsWith("237") && numero.length() == 12 ? numero.substring(3) : numero;
        if (local.length() < 5) {
            return "•".repeat(local.length());
        }
        return local.substring(0, 2) + "•".repeat(local.length() - 4) + local.substring(local.length() - 2);
    }
}
