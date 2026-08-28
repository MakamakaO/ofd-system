package com.fanny.ofd.storage;

import org.springframework.web.multipart.MultipartFile;

public interface R2StorageService {

  String uploadFile(MultipartFile file, String objectKey);

  String uploadBytes(byte[] bytes, String objectKey, String contentType);

  byte[] downloadFile(String objectKey);

  void deleteFile(String objectKey);

  String buildFileUrl(String objectKey);
}