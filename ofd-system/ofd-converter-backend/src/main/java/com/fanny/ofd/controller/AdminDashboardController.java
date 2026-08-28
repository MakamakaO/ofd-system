package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.service.DashboardService;
import com.fanny.ofd.vo.dashboard.DashboardStatsVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台概览接口。
 *
 * <p>用于管理员查看全站文件、任务和用户维度的汇总指标。
 */
@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

  @Resource
  private DashboardService dashboardService;

  /**
   * 获取管理员概览统计。
   *
   * @return 全站维度的统计结果，包含用户数、任务数、文件体量和趋势信息
   */
  @GetMapping("/stats")
  public Result<DashboardStatsVO> stats() {
    return Result.success(dashboardService.getAdminStats());
  }
}
