package com.fanny.ofd.service;

import com.fanny.ofd.vo.dashboard.DashboardStatsVO;

public interface DashboardService {

  DashboardStatsVO getUserStats(Long userId);

  DashboardStatsVO getAdminStats();
}
