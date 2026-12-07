package fr.logecampus.cite.domaine;

/**
 * Port de stockage des pièces justificatives et photos (bucket MinIO privé, AGENTS.md section 10).
 * Une implémentation simulée sert en DEV et en TEST.
 */
public interface StockageFichiers {

    /** Dépose le fichier et renvoie sa clé de stockage. */
    String deposer(String dossier, String typeMime, byte[] contenu);
}
