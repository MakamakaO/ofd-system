package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.DashboardService;
import com.fanny.ofd.vo.dashboard.DashboardStatsVO;
import jakarta.annotation.Resource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 用户工作台统计接口。
 *
 * <p>只返回当前登录用户自己的任务和文件统计，
 * 不混入管理员视角的全站数据。
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

  @Resource
  private DashboardService dashboardService;

  /**
   * 获取当前用户工作台统计数据。
   *
   * @param userDetails 当前登录用户
   * @return 当前用户的任务总数、成功率、文件分布和近 7 天趋势等统计信息
   */
  @GetMapping("/stats")
  public Result<DashboardStatsVO> stats(@AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(dashboardService.getUserStats(userDetails.getUserId()));
  }
}
