package org.chzz.market.image.service;

import java.time.Duration;
import java.util.List;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.model.ImageUploadKey;
import org.chzz.market.image.model.UploadUrl;

public class ImageUploadService implements CreateImageUploadUrls {
    private static final Duration VALIDITY = Duration.ofMinutes(2);

    private final ImageObjectStorage storage;

    public ImageUploadService(ImageObjectStorage storage) {
        this.storage = storage;
    }

    @Override
    public UploadUrl forProfile(long userId, String fileName) {
        return storage.presignUpload(ImageUploadKey.PROFILE.create(userId, fileName), VALIDITY);
    }

    @Override
    public List<UploadUrl> forAuction(long userId, List<String> fileNames) {
        return fileNames.stream()
                .map(fileName -> ImageUploadKey.AUCTION.create(userId, Integer.toString(fileName.hashCode())))
                .map(objectKey -> storage.presignUpload(objectKey, VALIDITY))
                .toList();
    }
}
