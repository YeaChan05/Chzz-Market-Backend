package org.chzz.market.domain.image.service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import org.springframework.web.util.UriUtils;

public final class PublicImageLinks {
    private PublicImageLinks() {
    }

    public static String create(String baseUrl, String objectKey) {
        return stripTrailingSlash(baseUrl) + "/" + UriUtils.encodePath(objectKey, StandardCharsets.UTF_8);
    }

    static String objectKey(String baseUrl, String imageUrl) {
        URI image = URI.create(imageUrl);
        String path = image.getRawPath();
        if (path == null || !path.startsWith("/") || imageUrl.startsWith("//")) {
            throw new IllegalArgumentException("Image URL has no supported path");
        }

        String basePath = stripTrailingSlash(URI.create(baseUrl).getRawPath());
        String prefix = basePath + "/";
        String rawKey = path.substring(path.startsWith(prefix) ? prefix.length() : 1);
        if (rawKey.isEmpty()) {
            throw new IllegalArgumentException("Image URL has no object key");
        }
        return UriUtils.decode(rawKey, StandardCharsets.UTF_8);
    }

    private static String stripTrailingSlash(String path) {
        int end = path.length();
        while (end > 0 && path.charAt(end - 1) == '/') {
            end--;
        }
        return path.substring(0, end);
    }
}
