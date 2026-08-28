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
    // 所有转换能力都按 handler 注册到 Spring，这里只负责根据“源格式 + 目标格式”做一次路由分发。
    return convertHandlers.stream()
        .filter(item -> item.support(sourceFormat, targetFormat))
        .findFirst()
        .orElseThrow(() -> new BusinessException(
            "暂不支持该转换类型：" + sourceFormat + " -> " + targetFormat
        ));
  }
}
