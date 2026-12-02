package org.chzz.market.image.infrastructure;

import java.time.Duration;
import org.chzz.market.image.model.UploadUrl;

public interface ImageObjectStorage {
    UploadUrl presignUpload(String objectKey, Duration validity);

    boolean exists(String objectKey);

    void delete(String objectKey);
}
