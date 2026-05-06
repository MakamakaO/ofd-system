package com.fanny.ofd.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
/**
 * 提交转换任务参数。
 */
public class SubmitConvertTaskDTO {

  /** 待转换源文件 ID。 */
  @NotNull(message = "源文件ID不能为空")
  private Long sourceFileId;

  /** 目标格式，例如 pdf、png、jpg、txt。 */
  @NotBlank(message = "目标格式不能为空")
  private String targetFormat;
}
