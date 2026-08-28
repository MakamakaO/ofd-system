package com.fanny.ofd.storage.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.config.R2Properties;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;

@Service
public class R2StorageServiceImpl implements R2StorageService {

  @Resource
  private S3Client s3Client;

  @Resource
  private R2Properties r2Properties;

  @Override
  public String uploadFile(MultipartFile file, String objectKey) {
    try {
      // R2 兼容 S3 API，这里直接复用 AWS S3 SDK 的 PutObjectRequest。
      PutObjectRequest putObjectRequest = PutObjectRequest.builder()
          .bucket(r2Properties.getBucketName())
          .key(objectKey)
          .contentType(file.getContentType())
          .build();

      s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));
      return buildFileUrl(objectKey);
    } catch (IOException e) {
      throw new BusinessException("文件上传失败：" + e.getMessage());
    }
  }

  @Override
  public String uploadBytes(byte[] bytes, String objectKey, String contentType) {
    // 转换结果通常已经在内存中是 byte[]，这里避免再落回本地文件后上传。
    PutObjectRequest putObjectRequest = PutObjectRequest.builder()
        .bucket(r2Properties.getBucketName())
        .key(objectKey)
        .contentType(contentType)
        .build();

    s3Client.putObject(putObjectRequest, RequestBody.fromBytes(bytes));
    return buildFileUrl(objectKey);
  }

  @Override
  public byte[] downloadFile(String objectKey) {
    try {
      GetObjectRequest getObjectRequest = GetObjectRequest.builder()
          .bucket(r2Properties.getBucketName())
          .key(objectKey)
          .build();

      // 下载时直接一次性读成 byte[]，便于后续交给转换器或下载接口直接返回。
      ResponseBytes<GetObjectResponse> responseBytes = s3Client.getObjectAsBytes(getObjectRequest);
      return responseBytes.asByteArray();
    } catch (Exception e) {
      throw new BusinessException("文件下载失败：" + e.getMessage());
    }
  }

  @Override
  public void deleteFile(String objectKey) {
    DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
        .bucket(r2Properties.getBucketName())
        .key(objectKey)
        .build();

    s3Client.deleteObject(deleteObjectRequest);
  }

  @Override
  public String buildFileUrl(String objectKey) {
    String publicUrl = r2Properties.getPublicUrl();
    if (publicUrl == null || publicUrl.isBlank()) {
      // 没有配置公网域名时，fileUrl 退化保存 objectKey，系统内部仍能正常定位文件。
      return objectKey;
    }
    if (publicUrl.endsWith("/")) {
      return publicUrl + objectKey;
    }
    return publicUrl + "/" + objectKey;
  }
}
