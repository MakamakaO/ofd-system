package com.fanny.ofd.dto.task;

import lombok.Data;

@Data
/**
 * 历史记录查询参数。
 */
public class ConvertRecordQueryDTO {
  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;
  /** 转换状态过滤。 */
  private String convertStatus;
  /** 源格式过滤。 */
  private String sourceFormat;
  /** 目标格式过滤。 */
  private String targetFormat;
}
