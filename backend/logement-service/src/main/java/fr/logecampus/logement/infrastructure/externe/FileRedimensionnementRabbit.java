package fr.logecampus.logement.infrastructure.externe;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import fr.logecampus.logement.domaine.annonce.Photo;
import fr.logecampus.logement.domaine.port.DepotAnnonces;
import fr.logecampus.logement.domaine.port.FileRedimensionnement;
import fr.logecampus.logement.domaine.port.StockagePhotos;

/** File « photos.redimensionnement » (architecture.md 2.3) : demande après validation, traitement en tâche de fond. */
@Component
class FileRedimensionnementRabbit implements FileRedimensionnement {

    private static final Logger LOG = LoggerFactory.getLogger(FileRedimensionnementRabbit.class);
    private static final String FILE = "photos.redimensionnement";

    private final RabbitTemplate rabbit;
    private final DepotAnnonces depot;
    private final StockagePhotos stockage;
    private final int largeurVignette;
    private final int largeurMoyenne;

    FileRedimensionnementRabbit(RabbitTemplate rabbit, DepotAnnonces depot, StockagePhotos stockage,
            @Value("${logecampus.photos.largeur-vignette:320}") int largeurVignette,
            @Value("${logecampus.photos.largeur-moyenne:1024}") int largeurMoyenne) {
        this.rabbit = rabbit;
        this.depot = depot;
        this.stockage = stockage;
        this.largeurVignette = largeurVignette;
        this.largeurMoyenne = largeurMoyenne;
    }

    @Override
    public void demander(UUID photoId) {
        Runnable envoi = () -> rabbit.convertAndSend(FILE, photoId.toString());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoi.run();
                }
            });
        } else {
            envoi.run();
        }
    }

    @RabbitListener(queues = FILE)
    @Transactional
    public void redimensionner(String photoId) throws IOException {
        Optional<Photo> trouvee = depot.photo(UUID.fromString(photoId));
        if (trouvee.isEmpty()) {
            return;
        }
        Photo photo = trouvee.get();
        byte[] originale = stockage.lire(photo.cleOriginale());
        Optional<byte[]> vignette = Redimensionneur.reduire(originale, largeurVignette);
        Optional<byte[]> moyenne = Redimensionneur.reduire(originale, largeurMoyenne);
        if (vignette.isEmpty() || moyenne.isEmpty()) {
            LOG.info("Photo {} non redimensionnée (format non lu) : l'originale est servie", photoId);
            return;
        }
        String base = photo.cleOriginale().replace("-originale", "");
        stockage.deposer(base + "-vignette.jpg", vignette.get(), "image/jpeg");
        stockage.deposer(base + "-moyenne.jpg", moyenne.get(), "image/jpeg");
        depot.enregistrerTailles(photo.id(), base + "-vignette.jpg", base + "-moyenne.jpg");
    }
}
