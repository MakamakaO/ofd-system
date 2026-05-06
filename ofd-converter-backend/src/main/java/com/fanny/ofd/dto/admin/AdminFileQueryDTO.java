package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
/**
 * 管理员文件列表查询参数。
 */
public class AdminFileQueryDTO {

  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;

  /** 按用户 ID 过滤。 */
  private Long userId;
  /** 按文件分类过滤，如 SOURCE、RESULT。 */
  private String fileCategory;
  /** 按文件扩展名过滤。 */
  private String fileExt;
}
