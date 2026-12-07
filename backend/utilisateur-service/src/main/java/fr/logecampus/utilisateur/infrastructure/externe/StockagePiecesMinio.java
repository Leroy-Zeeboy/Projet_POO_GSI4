package fr.logecampus.utilisateur.infrastructure.externe;

import java.io.ByteArrayInputStream;
import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import fr.logecampus.utilisateur.domaine.port.StockagePieces;
import io.minio.BucketExistsArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.http.Method;

/** Bucket MinIO privé « pieces » : jamais public, lecture par URL signée de courte durée. */
@Component
class StockagePiecesMinio implements StockagePieces {

    private final MinioClient minio;
    private final String bucket;
    private volatile boolean bucketPret;

    StockagePiecesMinio(@Value("${logecampus.minio.url:http://localhost:9000}") String url,
            @Value("${logecampus.minio.utilisateur:logecampus}") String utilisateur,
            @Value("${logecampus.minio.mot-de-passe:}") String motDePasse,
            @Value("${logecampus.minio.bucket-pieces:pieces}") String bucket) {
        this.minio = MinioClient.builder().endpoint(url).credentials(utilisateur, motDePasse).build();
        this.bucket = bucket;
    }

    @Override
    public void deposer(String cle, byte[] contenu, String typeMime) {
        try {
            preparerBucket();
            minio.putObject(PutObjectArgs.builder().bucket(bucket).object(cle)
                    .stream(new ByteArrayInputStream(contenu), contenu.length, -1).contentType(typeMime).build());
        } catch (Exception e) {
            throw new IllegalStateException("Dépôt de la pièce impossible", e);
        }
    }

    @Override
    public String urlSignee(String cle, Duration validite) {
        try {
            return minio.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().method(Method.GET).bucket(bucket)
                    .object(cle).expiry((int) validite.toSeconds()).build());
        } catch (Exception e) {
            throw new IllegalStateException("URL signée impossible", e);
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
