package fr.logecampus.logement.domaine.port;

import java.util.UUID;

/** Tâche RabbitMQ « photos.redimensionnement » : vignette et taille moyenne (EF-13). */
public interface FileRedimensionnement {

    void demander(UUID photoId);
}
