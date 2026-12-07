package fr.logecampus.logement.domaine.port;

/** Bucket MinIO « photos » (EF-13). */
public interface StockagePhotos {

    void deposer(String cle, byte[] contenu, String typeMime);

    byte[] lire(String cle);

    void supprimer(String cle);

    /** URL de lecture (signée, durée en configuration). */
    String url(String cle);
}
