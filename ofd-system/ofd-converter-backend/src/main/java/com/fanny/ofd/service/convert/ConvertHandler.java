package com.fanny.ofd.service.convert;

import com.fanny.ofd.entity.FileInfo;

public interface ConvertHandler {

  boolean support(String sourceFormat, String targetFormat);

  byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId);
}
