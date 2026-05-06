package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.service.DashboardService;
import com.fanny.ofd.vo.dashboard.DashboardStatsVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

  @Resource
  private DashboardService dashboardService;

  @GetMapping("/stats")
  public Result<DashboardStatsVO> stats() {
    return Result.success(dashboardService.getAdminStats());
  }
}
