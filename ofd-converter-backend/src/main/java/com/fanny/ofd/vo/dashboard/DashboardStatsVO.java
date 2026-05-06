package com.fanny.ofd.vo.dashboard;

import lombok.Data;

import java.util.List;

@Data
public class DashboardStatsVO {

  private Long totalTaskCount;
  private Long successTaskCount;
  private Long failedTaskCount;
  private Double successRate;

  private Long totalFileCount;
  private Long totalFileSize;

  private Long totalUserCount;
  private Long disabledUserCount;

  private List<FormatStatVO> formatStats;
  private List<TrendStatVO> trendStats;
}
