package com.fanny.ofd.dto.task;

import lombok.Data;

@Data
/**
 * 当前用户任务列表查询参数。
 */
public class ConvertTaskQueryDTO {
  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;
  /** 任务状态过滤。 */
  private String status;
}
