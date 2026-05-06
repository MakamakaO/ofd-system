package com.fanny.ofd.service.convert;

import com.fanny.ofd.common.exception.BusinessException;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DocumentConvertRouter {

  @Resource
  private List<ConvertHandler> convertHandlers;

  public ConvertHandler getHandler(String sourceFormat, String targetFormat) {
    return convertHandlers.stream()
        .filter(item -> item.support(sourceFormat, targetFormat))
        .findFirst()
        .orElseThrow(() -> new BusinessException(
            "暂不支持该转换类型：" + sourceFormat + " -> " + targetFormat
        ));
  }
}
