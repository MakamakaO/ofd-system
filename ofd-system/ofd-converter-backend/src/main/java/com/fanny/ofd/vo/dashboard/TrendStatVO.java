package com.fanny.ofd.vo.dashboard;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * 趋势统计项。
 */
public class TrendStatVO {

  /** 日期标签，通常为 MM-dd。 */
  private String date;
  /** 当日数量。 */
  private Long count;
}
