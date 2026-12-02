package org.chzz.market.domain.image.service;

import static org.chzz.market.domain.image.error.ImageErrorCode.IMAGE_DELETE_FAILED;
import static org.chzz.market.domain.image.error.ImageErrorCode.IMAGE_STORAGE_DISABLED;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chzz.market.domain.image.entity.Image;
import org.chzz.market.domain.image.error.exception.ImageException;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.infrastructure.ImageStorageException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@Slf4j
@RequiredArgsConstructor
public class ImageDeleteService {
    private final Optional<ImageObjectStorage> storage;

    /**
     * 객체 저장소에서 이미지 삭제
     */
    public void deleteImages(List<Image> images) {
        images.stream()
                .map(Image::getCdnPath)
                .forEach(this::deleteImage);
    }

    /**
     * 단일 이미지 삭제
     */
    private void deleteImage(String cdnPath) {
        try {
            String key = new URL(cdnPath).getPath().substring(1);
            ImageObjectStorage objectStorage = storage.orElseThrow(() -> new ImageException(IMAGE_STORAGE_DISABLED));
            objectStorage.delete(key);
            log.info("객체 저장소에서 이미지 삭제, Key : {}", key);
        } catch (ImageStorageException | MalformedURLException e) {
            throw new ImageException(IMAGE_DELETE_FAILED);
        }
    }
}

