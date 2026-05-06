package com.fanny.ofd.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "r2")
/**
 * R2 存储配置属性。
 *
 * <p>从 application.yml 读取对象存储连接信息，供上传、下载和删除逻辑复用。
 */
public class R2Properties {
  /** R2 S3 兼容 endpoint。 */
  private String endpoint;
  /** 访问对象存储使用的 access key。 */
  private String accessKey;
  /** 访问对象存储使用的 secret key。 */
  private String secretKey;
  /** 业务使用的 bucket 名称。 */
  private String bucketName;
  /** 对外访问文件时拼接使用的公网地址前缀。 */
  private String publicUrl;
}
