package com.fanny.ofd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

import jakarta.annotation.Resource;
import java.net.URI;

@Configuration
public class R2ClientConfig {

  @Resource
  private R2Properties r2Properties;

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