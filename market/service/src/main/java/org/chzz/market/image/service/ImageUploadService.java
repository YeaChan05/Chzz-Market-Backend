package org.chzz.market.image.service;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.model.UploadUrl;

public class ImageUploadService implements CreateImageUploadUrls {
    private static final Duration VALIDITY = Duration.ofMinutes(2);

    private final ImageObjectStorage storage;

    public ImageUploadService(ImageObjectStorage storage) {
        this.storage = storage;
    }

    @Override
    public UploadUrl forProfile(String fileName) {
        return storage.presignUpload("profile/" + UUID.randomUUID() + "/" + fileName, VALIDITY);
    }

    @Override
    public List<UploadUrl> forAuction(List<String> fileNames) {
        return fileNames.stream()
                .map(fileName -> "auction/" + UUID.randomUUID() + "/" + fileName.hashCode())
                .map(objectKey -> storage.presignUpload(objectKey, VALIDITY))
                .toList();
    }
}
