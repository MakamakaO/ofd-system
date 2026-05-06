package com.fanny.ofd.service.convert.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.storage.R2StorageService;
import jakarta.annotation.Resource;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;

@Component
public class PdfToImageConvertHandler implements ConvertHandler {

  private static final float DEFAULT_DPI = 144F;

  @Resource
  private R2StorageService r2StorageService;

  @Override
  public boolean support(String sourceFormat, String targetFormat) {
    return "pdf".equalsIgnoreCase(sourceFormat)
        && ("png".equalsIgnoreCase(targetFormat) || "jpg".equalsIgnoreCase(targetFormat));
  }

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    try {
      byte[] sourceBytes = r2StorageService.downloadFile(sourceFile.getObjectKey());
      return convertPdfToImage(sourceBytes, targetFormat);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException("PDF 转 " + targetFormat.toUpperCase() + " 失败：" + e.getMessage());
    }
  }

  private byte[] convertPdfToImage(byte[] sourceBytes, String targetFormat) throws Exception {
    try (PDDocument document = PDDocument.load(sourceBytes);
         ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      if (document.getNumberOfPages() <= 0) {
        throw new BusinessException("PDF 文档页数无效");
      }

      PDFRenderer renderer = new PDFRenderer(document);
      BufferedImage mergedImage = mergePages(renderer, document.getNumberOfPages(), "jpg".equalsIgnoreCase(targetFormat));
      boolean success = ImageIO.write(mergedImage, targetFormat, outputStream);
      if (!success) {
        throw new BusinessException("图片编码失败");
      }
      return outputStream.toByteArray();
    }
  }

  private BufferedImage mergePages(PDFRenderer renderer, int pageCount, boolean jpegMode) throws Exception {
    BufferedImage[] pages = new BufferedImage[pageCount];
    int totalHeight = 0;
    int maxWidth = 0;

    // PDF 和 OFD 的图片导出逻辑保持一致：统一输出一张纵向长图，减少多文件返回的复杂度。
    for (int i = 0; i < pageCount; i++) {
      BufferedImage pageImage = renderer.renderImageWithDPI(i, DEFAULT_DPI, ImageType.RGB);
      pages[i] = pageImage;
      totalHeight += pageImage.getHeight();
      maxWidth = Math.max(maxWidth, pageImage.getWidth());
    }

    int imageType = jpegMode ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
    BufferedImage merged = new BufferedImage(maxWidth, totalHeight, imageType);
    Graphics2D graphics = merged.createGraphics();

    try {
      // 不论输出 PNG 还是 JPG，都先用白底初始化画布，避免页面之间出现透明叠加痕迹。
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
}
