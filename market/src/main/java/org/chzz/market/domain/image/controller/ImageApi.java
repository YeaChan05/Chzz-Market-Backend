package org.chzz.market.domain.image.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.chzz.market.common.config.LoginUser;
import org.chzz.market.domain.image.dto.response.CreatePresignedUrlResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "image", description = "이미지 API")
@RequestMapping("/v1/image")
public interface ImageApi {

    @Operation(
            summary = "사용자 프로필 이미지 업로드를 위한 인증 url 발급",
            description = """
                    사용자가 프로필 이미지를 객체 저장소에 직접 업로드할 수 있는 URL을 발급합니다.
                    url의 인증 만료 시간은 2분입니다.
                    """
    )
    @ApiResponses(value = {

    })
    public ResponseEntity<CreatePresignedUrlResponse> createProfileImagePresignedUrl(@LoginUser Long userId, @RequestBody String fileName);

    @Operation(
            summary = "경매 이미지들을 업로드하기 위한 인증 url 발급",
            description = """
                    경매 이미지를 객체 저장소에 직접 업로드할 수 있는 URL을 발급합니다.
                    이미지 하나당 인증 url이 하나씩 필요합니다.
                    url의 인증 만료 시간은 2분입니다.
                    """
    )
    @ApiResponses(value = {

    })
    ResponseEntity<List<CreatePresignedUrlResponse>> createAuctionPresignedUrls(
            @LoginUser Long userId, @RequestBody List<String> requests);
}
