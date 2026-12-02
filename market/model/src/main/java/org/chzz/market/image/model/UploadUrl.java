package org.chzz.market.image.model;

import java.time.Instant;

public record UploadUrl(String objectKey, String uploadUrl, Instant expiration) {
}
