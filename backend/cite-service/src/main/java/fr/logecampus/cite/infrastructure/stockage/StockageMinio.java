package fr.logecampus.cite.infrastructure.stockage;

import java.io.ByteArrayInputStream;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;

import fr.logecampus.cite.domaine.StockageFichiers;

/** Pièces et photos dans un bucket MinIO privé : aucune URL publique (AGENTS.md, section 10). */
@Component
@ConditionalOnProperty(name = "logecampus.stockage.mode", havingValue = "minio", matchIfMissing = true)
class StockageMinio implements StockageFichiers {

    private final MinioClient client;
    private final String bucket;

    StockageMinio(@Value("${logecampus.stockage.url}") String url,
            @Value("${logecampus.stockage.utilisateur}") String utilisateur,
            @Value("${logecampus.stockage.mot-de-passe}") String motDePasse,
            @Value("${logecampus.stockage.bucket}") String bucket) {
        this.client = MinioClient.builder().endpoint(url).credentials(utilisateur, motDePasse).build();
        this.bucket = bucket;
    }

    @Override
    public String deposer(String dossier, String typeMime, byte[] contenu) {
        String cle = dossier + "/" + UUID.randomUUID();
        try {
            if (!client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(cle).contentType(typeMime)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1).build());
            return cle;
        } catch (Exception e) {
            throw new IllegalStateException("Dépôt du fichier impossible dans le stockage.", e);
        }
    }
}
