package com.fanny.ofd.service.impl;

import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.DocumentConvertService;
import com.fanny.ofd.service.convert.ConvertHandler;
import com.fanny.ofd.service.convert.DocumentConvertRouter;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class DocumentConvertServiceImpl implements DocumentConvertService {

  @Resource
  private DocumentConvertRouter documentConvertRouter;

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    String sourceFormat = sourceFile.getFileExt();
    ConvertHandler handler = documentConvertRouter.getHandler(sourceFormat, targetFormat);
    return handler.convert(sourceFile, targetFormat, taskId);
  }
}
