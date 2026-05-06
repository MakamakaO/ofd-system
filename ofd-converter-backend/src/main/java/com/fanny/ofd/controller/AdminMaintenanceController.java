package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.task.ExpiredFileCleanTask;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/maintenance")
public class AdminMaintenanceController {

  @Resource
  private ExpiredFileCleanTask expiredFileCleanTask;

  @PostMapping("/clean-expired-files")
  public Result<Void> cleanExpiredFiles() {
    expiredFileCleanTask.cleanExpiredFiles();
    return Result.success();
  }
}
