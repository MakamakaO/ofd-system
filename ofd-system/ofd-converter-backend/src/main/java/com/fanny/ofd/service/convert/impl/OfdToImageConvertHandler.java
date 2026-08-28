package com.fanny.ofd.service.convert.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.ofdrw.converter.ImageMaker;
import org.ofdrw.reader.OFDReader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class OfdToImageConvertHandler implements ConvertHandler {

  private static final double DEFAULT_PPM = 8.0D;

  @Resource
  private R2StorageService r2StorageService;

  @Value("${app.convert.temp-dir}")
  private String tempDir;

  @Override
  public boolean support(String sourceFormat, String targetFormat) {
    return "ofd".equalsIgnoreCase(sourceFormat)
        && ("png".equalsIgnoreCase(targetFormat) || "jpg".equalsIgnoreCase(targetFormat));
  }

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    Path workDir = null;
    Path sourcePath = null;

    try {
      workDir = Files.createDirectories(Path.of(tempDir, String.valueOf(taskId)));
      sourcePath = workDir.resolve("source.ofd");

      byte[] sourceBytes = r2StorageService.downloadFile(sourceFile.getObjectKey());
      Files.write(sourcePath, sourceBytes);

      return convertOfdToImage(sourcePath, targetFormat);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException("OFD 转 " + targetFormat.toUpperCase() + " 失败：" + e.getMessage());
    } finally {
      deleteQuietly(sourcePath);
      deleteQuietly(workDir);
    }
  }

  private byte[] convertOfdToImage(Path sourcePath, String targetFormat) throws Exception {
    try (OFDReader reader = new OFDReader(sourcePath);
         ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      ImageMaker imageMaker = new ImageMaker(reader, DEFAULT_PPM);
      int pageCount = reader.getNumberOfPages();
      if (pageCount <= 0) {
        throw new BusinessException("OFD 文档页数无效");
      }

      BufferedImage mergedImage = mergePages(imageMaker, pageCount, "jpg".equalsIgnoreCase(targetFormat));
      boolean success = ImageIO.write(mergedImage, targetFormat, outputStream);
      if (!success) {
        throw new BusinessException("图片编码失败");
      }
      return outputStream.toByteArray();
    }
  }

  private BufferedImage mergePages(ImageMaker imageMaker, int pageCount, boolean jpegMode) {
    BufferedImage[] pages = new BufferedImage[pageCount];
    int totalHeight = 0;
    int maxWidth = 0;

    // 当前实现把多页 OFD 渲染后纵向拼接成一张长图，便于浏览器端直接展示与下载。
    for (int i = 0; i < pageCount; i++) {
      BufferedImage pageImage = imageMaker.makePage(i);
      pages[i] = pageImage;
      totalHeight += pageImage.getHeight();
      maxWidth = Math.max(maxWidth, pageImage.getWidth());
    }

    int imageType = jpegMode ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
    BufferedImage merged = new BufferedImage(maxWidth, totalHeight, imageType);
    Graphics2D graphics = merged.createGraphics();

    try {
      // JPG 不支持透明通道，这里统一先铺白底，避免渲染后出现黑底或透明异常。
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, maxWidth, totalHeight);

      int offsetY = 0;
      for (BufferedImage page : pages) {
        graphics.drawImage(page, 0, offsetY, null);
        offsetY += page.getHeight();
      }
    } finally {
      graphics.dispose();
    }

    return merged;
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
