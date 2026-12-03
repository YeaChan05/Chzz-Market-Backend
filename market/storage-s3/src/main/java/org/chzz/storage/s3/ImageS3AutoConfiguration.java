package org.chzz.storage.s3;

import org.chzz.market.image.infrastructure.ImageObjectStorage;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.Assert;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.http.urlconnection.UrlConnectionHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@AutoConfiguration
@ConditionalOnProperty(prefix = "chzz.storage", name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnMissingBean(ImageObjectStorage.class)
@EnableConfigurationProperties(ImageS3Properties.class)
public class ImageS3AutoConfiguration {
    @Bean
    S3ImageObjectStorage s3ImageObjectStorage(ImageS3Properties properties) {
        Assert.hasText(properties.bucket(), "chzz.storage.s3.bucket is required");
        Assert.hasText(properties.region(), "chzz.storage.s3.region is required");
        Assert.hasText(properties.accessKey(), "chzz.storage.s3.access-key is required");
        Assert.hasText(properties.secretKey(), "chzz.storage.s3.secret-key is required");

        var credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(properties.accessKey(), properties.secretKey()));
        var region = Region.of(properties.region());
        var client = S3Client.builder().credentialsProvider(credentials).region(region)
                .httpClientBuilder(UrlConnectionHttpClient.builder())
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.pathStyleAccess())
                        .chunkedEncodingEnabled(false)
                        .build());
        var presigner = S3Presigner.builder().credentialsProvider(credentials).region(region)
                .serviceConfiguration(S3Configuration.builder()
                        .pathStyleAccessEnabled(properties.pathStyleAccess())
                        .checksumValidationEnabled(false)
                        .build());
        if (properties.endpoint() != null) {
            client.endpointOverride(properties.endpoint());
            presigner.endpointOverride(properties.endpoint());
        }
        S3Presigner signer = presigner.build();
        try {
            return new S3ImageObjectStorage(client.build(), signer, properties.bucket());
        } catch (RuntimeException e) {
            signer.close();
            throw e;
        }
    }
}
