package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.service.ConvertCapabilityService;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class ConvertCapabilityServiceImpl implements ConvertCapabilityService {

  private static final Set<String> SUPPORTED_PAIRS = Set.of(
      "ofd->pdf",
      "ofd->png",
      "ofd->jpg",
      "ofd->txt",
      "pdf->ofd",
      "pdf->png",
      "pdf->jpg",
      "pdf->txt"
  );

  @Override
  public boolean isSupported(String sourceFormat, String targetFormat) {
    String source = normalize(sourceFormat);
    String target = normalize(targetFormat);
    return SUPPORTED_PAIRS.contains(source + "->" + target);
  }

  @Override
  public void validate(String sourceFormat, String targetFormat) {
    if (!isSupported(sourceFormat, targetFormat)) {
      throw new BusinessException(
          "当前暂不支持该转换类型：" + normalize(sourceFormat) + " -> " + normalize(targetFormat)
      );
    }
  }

  private String normalize(String value) {
    return value == null ? "" : value.toLowerCase();
  }
}
