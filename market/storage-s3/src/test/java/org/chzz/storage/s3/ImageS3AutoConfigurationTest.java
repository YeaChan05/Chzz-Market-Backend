package org.chzz.storage.s3;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import java.net.URI;
import java.time.Duration;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

class ImageS3AutoConfigurationTest {
    private final ApplicationContextRunner context = new ApplicationContextRunner()
            .withUserConfiguration(TestApplication.class);

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class TestApplication {
    }

    @Test
    void disabledStorageDoesNotRequireS3Settings() {
        context.withPropertyValues("chzz.storage.enabled=false")
                .run(app -> assertThat(app).doesNotHaveBean(ImageObjectStorage.class));
    }

    @Test
    void suppliedStorageReplacesTheS3Adapter() {
        var storage = mock(ImageObjectStorage.class);
        context.withBean(ImageObjectStorage.class, () -> storage)
                .run(app -> {
                    assertThat(app).hasSingleBean(ImageObjectStorage.class);
                    assertThat(app.getBean(ImageObjectStorage.class)).isSameAs(storage);
                });
    }

    @Test
    void missingSettingsFailStartupWhenStorageIsEnabled() {
        context.run(app -> assertThat(app.getStartupFailure())
                .hasRootCauseMessage("chzz.storage.s3.bucket is required"));
    }

    @Test
    void signsR2PutWithoutExtraBrowserHeaders() {
        context.withPropertyValues(
                        "chzz.storage.s3.bucket=image-demo",
                        "chzz.storage.s3.region=auto",
                        "chzz.storage.s3.endpoint=https://account.r2.cloudflarestorage.com",
                        "chzz.storage.s3.path-style-access=true",
                        "chzz.storage.s3.access-key=test",
                        "chzz.storage.s3.secret-key=test")
                .run(app -> {
                    var upload = app.getBean(ImageObjectStorage.class)
                            .presignUpload("auction/example/image.jpg", Duration.ofMinutes(2));
                    URI uri = URI.create(upload.uploadUrl());
                    assertThat(uri.getHost()).isEqualTo("account.r2.cloudflarestorage.com");
                    assertThat(uri.getPath()).isEqualTo("/image-demo/auction/example/image.jpg");
                    assertThat(uri.getQuery()).contains("X-Amz-Expires=120", "X-Amz-SignedHeaders=host&")
                            .doesNotContain("x-amz-checksum");
                    assertThat(upload.objectKey()).isEqualTo("auction/example/image.jpg");
                });
    }
}
