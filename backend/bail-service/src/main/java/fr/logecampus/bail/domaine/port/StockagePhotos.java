package fr.logecampus.bail.domaine.port;

/** Photos des états des lieux (MinIO). */
public interface StockagePhotos {

    void deposer(String cle, byte[] contenu, String typeMime);

    String url(String cle);
}
