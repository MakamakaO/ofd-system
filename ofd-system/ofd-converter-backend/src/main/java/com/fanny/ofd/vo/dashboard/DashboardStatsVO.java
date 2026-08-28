package com.fanny.ofd.vo.dashboard;

import lombok.Data;

import java.util.List;

@Data
/**
 * 仪表盘统计视图对象。
 *
 * <p>用户端和管理员端共用同一套结构，管理员端会额外返回用户维度统计。
 */
public class DashboardStatsVO {

  /** 任务总数。 */
  private Long totalTaskCount;
  /** 成功任务数。 */
  private Long successTaskCount;
  /** 失败任务数。 */
  private Long failedTaskCount;
  /** 成功率百分比数值，例如 66.7。 */
  private Double successRate;

  /** 文件总数。 */
  private Long totalFileCount;
  /** 文件总大小，单位字节。 */
  private Long totalFileSize;

  /** 管理员端可见的用户总数。 */
  private Long totalUserCount;
  /** 管理员端可见的禁用用户数。 */
  private Long disabledUserCount;

  /** 文件格式分布。 */
  private List<FormatStatVO> formatStats;
  /** 最近 7 天趋势数据。 */
  private List<TrendStatVO> trendStats;
}
