package com.fanny.ofd.dto.file;

import lombok.Data;

@Data
/**
 * 文件中心列表查询参数。
 */
public class FileQueryDTO {
  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;
  /** 文件分类过滤。 */
  private String fileCategory;
  /** 文件格式过滤。 */
  private String fileExt;
}
