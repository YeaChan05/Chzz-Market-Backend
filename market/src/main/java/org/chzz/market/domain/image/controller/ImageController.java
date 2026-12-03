package org.chzz.market.domain.image.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.chzz.market.common.config.LoginUser;
import org.chzz.market.domain.image.dto.response.CreatePresignedUrlResponse;
import org.chzz.market.image.service.CreateImageUploadUrls;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "chzz.storage", name = "enabled", havingValue = "true", matchIfMissing = true)
@RequestMapping("/v1/image")
public class ImageController implements ImageApi {
    private final CreateImageUploadUrls imageUploadUrls;

    @Override
    @PostMapping("/profile")
    public ResponseEntity<CreatePresignedUrlResponse> createProfileImagePresignedUrl(@LoginUser Long userId, final String fileName) {
        CreatePresignedUrlResponse response = CreatePresignedUrlResponse.from(imageUploadUrls.forProfile(userId, fileName));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    @PostMapping("/auction")
    public ResponseEntity<List<CreatePresignedUrlResponse>> createAuctionPresignedUrls(@LoginUser Long userId, final List<String> requests) {
        List<CreatePresignedUrlResponse> presignedUrls = imageUploadUrls.forAuction(userId, requests).stream()
                .map(CreatePresignedUrlResponse::from)
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(presignedUrls);
    }
}
