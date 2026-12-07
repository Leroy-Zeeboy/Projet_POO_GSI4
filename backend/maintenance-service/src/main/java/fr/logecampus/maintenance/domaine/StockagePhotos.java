package fr.logecampus.maintenance.domaine;

/** Port de stockage des photos d'incident (bucket MinIO privé en infrastructure). */
public interface StockagePhotos {

    void deposer(String cle, Photo photo);

    Photo lire(String cle);
}
