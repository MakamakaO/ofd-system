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
      return objectKey;
    }
    if (publicUrl.endsWith("/")) {
      return publicUrl + objectKey;
    }
    return publicUrl + "/" + objectKey;
  }
}