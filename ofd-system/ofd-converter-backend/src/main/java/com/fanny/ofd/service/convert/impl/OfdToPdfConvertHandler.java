package com.fanny.ofd.service.convert.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.ofdrw.converter.PdfboxMaker;
import org.ofdrw.reader.OFDReader;
import org.ofdrw.reader.PageInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class OfdToPdfConvertHandler implements ConvertHandler {

  @Resource
  private R2StorageService r2StorageService;

  @Value("${app.convert.temp-dir}")
  private String tempDir;

  @Override
  public boolean support(String sourceFormat, String targetFormat) {
    return "ofd".equalsIgnoreCase(sourceFormat)
        && "pdf".equalsIgnoreCase(targetFormat);
  }

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    Path workDir = null;
    Path sourcePath = null;
    Path pdfPath = null;

    try {
      workDir = Files.createDirectories(Path.of(tempDir, String.valueOf(taskId)));
      sourcePath = workDir.resolve("source.ofd");
      pdfPath = workDir.resolve("result.pdf");

      byte[] sourceBytes = r2StorageService.downloadFile(sourceFile.getObjectKey());
      Files.write(sourcePath, sourceBytes);

      convertOfdToPdf(sourcePath, pdfPath);

      return Files.readAllBytes(pdfPath);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException("OFD 转 PDF 失败：" + e.getMessage());
    } finally {
      deleteQuietly(sourcePath);
      deleteQuietly(pdfPath);
      deleteQuietly(workDir);
    }
  }

  private void convertOfdToPdf(Path sourcePath, Path pdfPath) throws IOException {
    try (OFDReader reader = new OFDReader(sourcePath);
        PDDocument pdfDocument = new PDDocument()) {
      PdfboxMaker pdfMaker = new PdfboxMaker(reader, pdfDocument);

      for (PageInfo pageInfo : reader.getPageList()) {
        pdfMaker.makePage(pageInfo);
      }

      pdfDocument.save(pdfPath.toFile());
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
