package org.chzz.market.domain.image;

import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.service.CreateImageUploadUrls;
import org.chzz.market.image.service.ImageUploadService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "chzz.storage", name = "enabled", havingValue = "true", matchIfMissing = true)
class ImageUploadConfiguration {
    @Bean
    CreateImageUploadUrls imageUploadUrls(ImageObjectStorage storage) {
        return new ImageUploadService(storage);
    }
}
