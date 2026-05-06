package com.fanny.ofd.service;

import com.fanny.ofd.entity.FileInfo;

public interface DocumentConvertService {

  byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId);
}
