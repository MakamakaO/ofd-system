package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
/**
 * 管理员任务列表查询参数。
 */
public class AdminTaskQueryDTO {

  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;

  /** 按用户 ID 过滤。 */
  private Long userId;
  /** 按任务状态过滤。 */
  private String status;
}
