package com.fanny.ofd.service.convert.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.ofdrw.converter.ofdconverter.PDFConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class PdfToOfdConvertHandler implements ConvertHandler {

  @Resource
  private R2StorageService r2StorageService;

  @Value("${app.convert.temp-dir}")
  private String tempDir;

  @Override
  public boolean support(String sourceFormat, String targetFormat) {
    return "pdf".equalsIgnoreCase(sourceFormat)
        && "ofd".equalsIgnoreCase(targetFormat);
  }

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    Path workDir = null;
    Path sourcePath = null;
    Path ofdPath = null;

    try {
      // PDF -> OFD 仍然需要经过本地临时文件，因为 OFDRW 的转换器以文件路径为主要输入输出。
      workDir = Files.createDirectories(Path.of(tempDir, String.valueOf(taskId)));
      sourcePath = workDir.resolve("source.pdf");
      ofdPath = workDir.resolve("result.ofd");

      byte[] sourceBytes = r2StorageService.downloadFile(sourceFile.getObjectKey());
      Files.write(sourcePath, sourceBytes);

      convertPdfToOfd(sourcePath, ofdPath);

      return Files.readAllBytes(ofdPath);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException("PDF 转 OFD 失败：" + e.getMessage());
    } finally {
      deleteQuietly(sourcePath);
      deleteQuietly(ofdPath);
      deleteQuietly(workDir);
    }
  }

  private void convertPdfToOfd(Path sourcePath, Path ofdPath) throws Exception {
    // 这里直接调用 OFDRW 提供的 PDFConverter，把 PDF 渲染结果写入目标 OFD 文件。
    try (PDFConverter converter = new PDFConverter(ofdPath)) {
      converter.convert(sourcePath);
    }
  }

  private void deleteQuietly(Path path) {
    if (path == null) {
      return;
    }
    try {
      Files.deleteIfExists(path);
    } catch (Exception ignored) {
    }
  }
}
