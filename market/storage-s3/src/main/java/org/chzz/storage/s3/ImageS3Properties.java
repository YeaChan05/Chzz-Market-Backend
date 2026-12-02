package org.chzz.storage.s3;

import java.net.URI;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("chzz.storage.s3")
record ImageS3Properties(String bucket, String region, URI endpoint, boolean pathStyleAccess,
                         String accessKey, String secretKey) {
}
