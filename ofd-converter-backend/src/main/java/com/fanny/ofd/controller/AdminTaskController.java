package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.service.AdminTaskService;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/tasks")
public class AdminTaskController {

  @Resource
  private AdminTaskService adminTaskService;

  @GetMapping
  public Result<IPage<ConvertTaskVO>> list(AdminTaskQueryDTO queryDTO) {
    return Result.success(adminTaskService.pageList(queryDTO));
  }

  @GetMapping("/{id}")
  public Result<ConvertTaskVO> detail(@PathVariable Long id) {
    return Result.success(adminTaskService.getDetail(id));
  }

  @PostMapping("/{id}/retry")
  public Result<String> retry(@PathVariable Long id) {
    Long taskId = adminTaskService.retry(id);
    return Result.success(String.valueOf(taskId));
  }
}
