package org.chzz.market.domain.image.dto.response;

import java.util.Date;
import org.chzz.market.image.model.UploadUrl;

public record CreatePresignedUrlResponse(String objectKey,
                                         String uploadUrl,
                                         Date expiration) {
    public static CreatePresignedUrlResponse from(UploadUrl upload) {
        return new CreatePresignedUrlResponse(upload.objectKey(), upload.uploadUrl(), Date.from(upload.expiration()));
    }
}
