package org.chzz.market.domain.image.service;

import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.chzz.market.domain.image.error.ImageErrorCode;
import org.chzz.market.domain.image.error.exception.ImageException;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.model.ImageUploadKey;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ObjectKeyValidator {
    private final Optional<ImageObjectStorage> storage;

    public void validate(ImageUploadKey purpose, long userId, String objectKey) {
        if (!purpose.belongsTo(userId, objectKey)) {
            throw new ImageException(ImageErrorCode.INVALID_OBJECT_KEY);
        }
        ImageObjectStorage objectStorage = storage.orElseThrow(
                () -> new ImageException(ImageErrorCode.IMAGE_STORAGE_DISABLED));
        if (!objectStorage.exists(objectKey)) {
            throw new ImageException(ImageErrorCode.INVALID_OBJECT_KEY);
        }
    }
}
