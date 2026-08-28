package com.fanny.ofd.service.impl;

import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.service.DocumentConvertService;
import com.fanny.ofd.util.MockConvertUtil;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Profile("mock")
@Service
public class MockDocumentConvertServiceImpl implements DocumentConvertService {

  @Override
  public byte[] convert(FileInfo sourceFile, String targetFormat, Long taskId) {
    return MockConvertUtil.buildMockResultContent(
        sourceFile.getOriginalName(),
        sourceFile.getFileExt(),
        targetFormat,
        taskId
    );
  }
}
