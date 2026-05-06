package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.task.ExpiredFileCleanTask;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员运维接口。
 *
 * <p>用于触发定时任务以外的手动维护动作。
 */
@RestController
@RequestMapping("/admin/maintenance")
public class AdminMaintenanceController {

  @Resource
  private ExpiredFileCleanTask expiredFileCleanTask;

  /**
   * 立即执行一次过期文件清理。
   *
   * @return 通用成功结果
   */
  @PostMapping("/clean-expired-files")
  public Result<Void> cleanExpiredFiles() {
    expiredFileCleanTask.cleanExpiredFiles();
    return Result.success();
  }
}
