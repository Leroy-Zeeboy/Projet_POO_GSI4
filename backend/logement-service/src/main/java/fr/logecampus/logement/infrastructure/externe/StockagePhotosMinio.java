package fr.logecampus.logement.infrastructure.externe;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.logecampus.logement.domaine.port.StockagePhotos;
import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;

/** Bucket MinIO « photos » (EF-13) ; lecture par URL signée dont la durée vient de la configuration. */
@Component
class StockagePhotosMinio implements StockagePhotos {

    private final MinioClient minio;
    private final String bucket;
    private final Duration validiteUrl;
    private volatile boolean bucketPret;

    StockagePhotosMinio(@Value("${logecampus.minio.url:http://localhost:9000}") String url,
            @Value("${logecampus.minio.utilisateur:logecampus}") String utilisateur,
            @Value("${logecampus.minio.mot-de-passe:}") String motDePasse,
            @Value("${logecampus.minio.bucket-photos:photos}") String bucket,
            @Value("${logecampus.photos.validite-url:PT12H}") Duration validiteUrl) {
        this.minio = MinioClient.builder().endpoint(url).credentials(utilisateur, motDePasse).build();
        this.bucket = bucket;
        this.validiteUrl = validiteUrl;
    }

    @Override
    public void deposer(String cle, byte[] contenu, String typeMime) {
        try {
            preparerBucket();
            minio.putObject(PutObjectArgs.builder().bucket(bucket).object(cle)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1).contentType(typeMime).build());
        } catch (Exception e) {
            throw new IllegalStateException("Dépôt de la photo impossible", e);
        }
    }

    @Override
    public byte[] lire(String cle) {
        try (InputStream flux = minio.getObject(GetObjectArgs.builder().bucket(bucket).object(cle).build())) {
            return flux.readAllBytes();
        } catch (Exception e) {
            throw new IllegalStateException("Lecture de la photo impossible", e);
        }
    }

    @Override
    public void supprimer(String cle) {
        try {
            minio.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(cle).build());
        } catch (Exception e) {
            throw new IllegalStateException("Suppression de la photo impossible", e);
        }
    }

    @Override
    public String url(String cle) {
        try {
            return minio.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(Method.GET).bucket(bucket)
                    .object(cle).expiry((int) validiteUrl.toSeconds()).build());
        } catch (Exception e) {
            throw new IllegalStateException("URL de photo impossible", e);
        }
    }

    private void preparerBucket() throws Exception {
        if (!bucketPret) {
            if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketPret = true;
        }
    }
}
