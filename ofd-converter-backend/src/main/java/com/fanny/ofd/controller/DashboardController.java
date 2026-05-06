package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.DashboardService;
import com.fanny.ofd.vo.dashboard.DashboardStatsVO;
import jakarta.annotation.Resource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

  @Resource
  private DashboardService dashboardService;

  @GetMapping("/stats")
  public Result<DashboardStatsVO> stats(@AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(dashboardService.getUserStats(userDetails.getUserId()));
  }
}
