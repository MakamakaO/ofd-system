package com.fanny.ofd.vo.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * 文件格式分布项。
 */
public class FormatStatVO {

  /** 文件格式。 */
  private String format;
  /** 对应数量。 */
  private Long count;
}
