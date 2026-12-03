package org.chzz.market.domain.image.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.chzz.market.domain.image.error.ImageErrorCode;
import org.chzz.market.domain.image.error.exception.ImageException;
import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.chzz.market.image.model.ImageUploadKey;
import org.chzz.market.image.model.UploadUrl;
import org.chzz.market.image.service.ImageUploadService;
import org.junit.jupiter.api.Test;

class ImageUploadOwnershipTest {
    private final ImageObjectStorage storage = mock(ImageObjectStorage.class);
    private final ObjectKeyValidator validator = new ObjectKeyValidator(Optional.of(storage));

    @Test
    void 발급받은_사용자는_업로드한_상품_사진을_연결할_수_있다() {
        when(storage.presignUpload(anyString(), eq(Duration.ofMinutes(2)))).thenAnswer(call ->
                new UploadUrl(call.getArgument(0), "https://example.test/upload", Instant.EPOCH));
        var url = new ImageUploadService(storage).forAuction(42L, List.of("사진.png")).get(0);
        when(storage.exists(url.objectKey())).thenReturn(true);

        assertThat(url.objectKey()).matches("auction/[0-9a-f-]{36}/42_-?[0-9]+");
        validator.validate(ImageUploadKey.AUCTION, 42L, url.objectKey());
    }

    @Test
    void 다른_사용자의_이미지와_다른_용도의_이미지는_저장소_조회_전에_거절한다() {
        String otherUserAuction = ImageUploadKey.AUCTION.create(142L, "picture");
        String ownProfile = ImageUploadKey.PROFILE.create(42L, "profile.png");

        assertThatThrownBy(() -> validator.validate(ImageUploadKey.AUCTION, 42L, otherUserAuction))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_OBJECT_KEY);
        assertThatThrownBy(() -> validator.validate(ImageUploadKey.AUCTION, 42L, ownProfile))
                .isInstanceOf(ImageException.class)
                .extracting("errorCode").isEqualTo(ImageErrorCode.INVALID_OBJECT_KEY);
        verifyNoInteractions(storage);
    }
}
