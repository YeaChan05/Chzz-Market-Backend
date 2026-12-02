package org.chzz.market.common;

import static org.mockito.Mockito.mock;

import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

@TestConfiguration(proxyBeanMethods = false)
public class ImageStorageTestConfig {
    @Bean
    ImageObjectStorage imageObjectStorage() {
        return mock(ImageObjectStorage.class);
    }
}
