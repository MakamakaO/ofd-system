package com.fanny.ofd.util;

import java.util.UUID;

public class FileUtil {

  public static String getExtension(String fileName) {
    if (fileName == null || !fileName.contains(".")) {
      return "";
    }
    return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
  }

  public static String generateStoredFileName(String originalFileName) {
    String ext = getExtension(originalFileName);
    String uuid = UUID.randomUUID().toString().replace("-", "");
    return ext.isEmpty() ? uuid : uuid + "." + ext;
  }

  public static String buildObjectKey(Long userId, String category, String storedFileName) {
    return "ofd/" + userId + "/" + category.toLowerCase() + "/" + storedFileName;
  }
}