package com.fanny.ofd.dto.config;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateFileExpireDaysDTO {

  @NotNull(message = "文件保留天数不能为空")
  private Integer days;
}
