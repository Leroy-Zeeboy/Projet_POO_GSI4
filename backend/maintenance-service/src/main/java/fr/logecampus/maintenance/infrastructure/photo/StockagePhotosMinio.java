package fr.logecampus.maintenance.infrastructure.photo;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.logecampus.maintenance.domaine.Photo;
import fr.logecampus.maintenance.domaine.StockagePhotos;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;

/** Photos d'incident dans un bucket MinIO privé : lues seulement à travers l'API, après contrôle d'accès. */
@Component
class StockagePhotosMinio implements StockagePhotos {

    private final MinioClient minio;
    private final String bucket;
    private volatile boolean bucketPret;

    StockagePhotosMinio(
            @Value("${logecampus.minio.url}") String url,
            @Value("${logecampus.minio.utilisateur}") String utilisateur,
            @Value("${logecampus.minio.mot-de-passe}") String motDePasse,
            @Value("${logecampus.minio.bucket}") String bucket) {
        this.minio = MinioClient.builder().endpoint(url).credentials(utilisateur, motDePasse).build();
        this.bucket = bucket;
    }

    @Override
    public void deposer(String cle, Photo photo) {
        try {
            preparerBucket();
            minio.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(cle)
                    .contentType(photo.typeMime())
                    .stream(new ByteArrayInputStream(photo.contenu()), photo.contenu().length, -1)
                    .build());
        } catch (Exception e) {
            throw new IllegalStateException("Dépôt de la photo impossible", e);
        }
    }

    @Override
    public Photo lire(String cle) {
        try (InputStream flux = minio.getObject(GetObjectArgs.builder().bucket(bucket).object(cle).build())) {
            String type = minio.statObject(StatObjectArgs.builder().bucket(bucket).object(cle).build()).contentType();
            return new Photo(flux.readAllBytes(), type);
        } catch (Exception e) {
            throw new IllegalStateException("Lecture de la photo impossible", e);
        }
    }

    private void preparerBucket() throws Exception {
        if (bucketPret) {
            return;
        }
        if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
            minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
        bucketPret = true;
    }
}
