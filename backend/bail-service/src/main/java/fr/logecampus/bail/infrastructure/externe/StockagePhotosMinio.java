package fr.logecampus.bail.infrastructure.externe;

import java.io.ByteArrayInputStream;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.logecampus.bail.domaine.port.StockagePhotos;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;

/** Photos des états des lieux dans MinIO ; lecture par URL signée. */
@Component
class StockagePhotosMinio implements StockagePhotos {

    private final MinioClient minio;
    private final String bucket;
    private final Duration validiteUrl;
    private volatile boolean bucketPret;

    StockagePhotosMinio(@Value("${logecampus.minio.url:http://localhost:9000}") String url,
            @Value("${logecampus.minio.utilisateur:logecampus}") String utilisateur,
            @Value("${logecampus.minio.mot-de-passe:}") String motDePasse,
            @Value("${logecampus.minio.bucket-etats-des-lieux:etats-des-lieux}") String bucket,
            @Value("${logecampus.etats-des-lieux.validite-url:PT1H}") Duration validiteUrl) {
        this.minio = MinioClient.builder().endpoint(url).credentials(utilisateur, motDePasse).build();
        this.bucket = bucket;
        this.validiteUrl = validiteUrl;
    }

    @Override
    public void deposer(String cle, byte[] contenu, String typeMime) {
        try {
            if (!bucketPret) {
                if (!minio.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                    minio.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                }
                bucketPret = true;
            }
            minio.putObject(PutObjectArgs.builder().bucket(bucket).object(cle)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1).contentType(typeMime).build());
        } catch (Exception e) {
            throw new IllegalStateException("Dépôt de la photo impossible", e);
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
}
