package com.fanny.ofd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import jakarta.annotation.Resource;
import java.net.URI;

/**
 * Cloudflare R2 客户端配置。
 *
 * <p>R2 兼容 S3 协议，因此这里直接复用 AWS S3 SDK 客户端。
 */
@Configuration
public class R2ClientConfig {

  @Resource
  private R2Properties r2Properties;

  /**
   * 创建 S3Client Bean。
   *
   * @return 指向 R2 endpoint 的 S3 兼容客户端
   */
  @Bean
  public S3Client s3Client() {
    return S3Client.builder()
        .endpointOverride(URI.create(r2Properties.getEndpoint()))
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create(
                    r2Properties.getAccessKey(),
                    r2Properties.getSecretKey()
                )
            )
        )
        .region(Region.US_EAST_1)
        .forcePathStyle(true)
        .build();
  }
}
