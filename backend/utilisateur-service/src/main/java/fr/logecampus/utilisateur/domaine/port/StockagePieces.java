package fr.logecampus.utilisateur.domaine.port;

import java.time.Duration;

/** Bucket privé des pièces justificatives (MinIO) ; lecture par URL signée de courte durée. */
public interface StockagePieces {

    void deposer(String cle, byte[] contenu, String typeMime);

    String urlSignee(String cle, Duration validite);
}
