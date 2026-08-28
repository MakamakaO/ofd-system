package com.fanny.ofd.dto.config;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
/**
 * 全局文件保留天数更新参数。
 */
public class UpdateFileExpireDaysDTO {

  /** 文件统一保留天数。 */
  @NotNull(message = "文件保留天数不能为空")
  private Integer days;
}
