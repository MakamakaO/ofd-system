package com.fanny.ofd.service.convert.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.ofdrw.converter.export.TextExporter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

@Component
public class OfdToTextConvertHandler implements ConvertHandler {

  @Resource
  private R2StorageService r2StorageService;

  @Override
  public boolean support(String sourceFormat, String targetFormat) {
    return "ofd".equalsIgnoreCase(sourceFormat)
        && "txt".equalsIgnoreCase(targetFormat);
  }

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    try {
      byte[] sourceBytes = r2StorageService.downloadFile(sourceFile.getObjectKey());
      return convertOfdToText(sourceBytes);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException("OFD 转 TXT 失败：" + e.getMessage());
    }
  }

  private byte[] convertOfdToText(byte[] sourceBytes) throws Exception {
    try (ByteArrayInputStream inputStream = new ByteArrayInputStream(sourceBytes);
         ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
         TextExporter exporter = new TextExporter(inputStream, outputStream)) {
      exporter.export();
      return outputStream.toByteArray();
    }
  }
}
