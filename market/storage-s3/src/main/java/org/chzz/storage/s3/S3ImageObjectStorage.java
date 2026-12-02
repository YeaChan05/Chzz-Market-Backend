package org.chzz.storage.s3;

import java.time.Duration;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.infrastructure.ImageStorageException;
import org.chzz.market.image.model.UploadUrl;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

final class S3ImageObjectStorage implements ImageObjectStorage, AutoCloseable {
    private final S3Client client;
    private final S3Presigner presigner;
    private final String bucket;

    S3ImageObjectStorage(S3Client client, S3Presigner presigner, String bucket) {
        this.client = client;
        this.presigner = presigner;
        this.bucket = bucket;
    }

    @Override
    public UploadUrl presignUpload(String objectKey, Duration validity) {
        try {
            var signed = presigner.presignPutObject(builder -> builder
                    .signatureDuration(validity)
                    .putObjectRequest(request -> request.bucket(bucket).key(objectKey)));
            return new UploadUrl(objectKey, signed.url().toString(), signed.expiration());
        } catch (SdkException e) {
            throw new ImageStorageException("Could not sign image upload", e);
        }
    }

    @Override
    public boolean exists(String objectKey) {
        try {
            client.headObject(request -> request.bucket(bucket).key(objectKey));
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw new ImageStorageException("Could not read image metadata", e);
        } catch (SdkException e) {
            throw new ImageStorageException("Could not read image metadata", e);
        }
    }

    @Override
    public void delete(String objectKey) {
        try {
            client.deleteObject(request -> request.bucket(bucket).key(objectKey));
        } catch (SdkException e) {
            throw new ImageStorageException("Could not delete image", e);
        }
    }

    @Override
    public void close() {
        try (client; presigner) {
            // Both AWS clients are owned by this adapter.
        }
    }
}
