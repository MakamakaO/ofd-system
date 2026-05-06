package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.service.AdminTaskService;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员任务管理接口。
 *
 * <p>提供全站任务分页查询、详情查看和失败任务重试能力。
 */
@RestController
@RequestMapping("/admin/tasks")
public class AdminTaskController {

  @Resource
  private AdminTaskService adminTaskService;

  /**
   * 分页查询任务列表。
   *
   * @param queryDTO 查询条件，包含用户 ID、任务状态和分页参数
   * @return 后台任务列表分页结果
   */
  @GetMapping
  public Result<IPage<ConvertTaskVO>> list(AdminTaskQueryDTO queryDTO) {
    return Result.success(adminTaskService.pageList(queryDTO));
  }

  /**
   * 查询任务详情。
   *
   * @param id 任务 ID
   * @return 任务详情，包含实时状态和进度
   */
  @GetMapping("/{id}")
  public Result<ConvertTaskVO> detail(@PathVariable Long id) {
    return Result.success(adminTaskService.getDetail(id));
  }

  /**
   * 重试失败任务。
   *
   * @param id 原任务 ID
   * @return 新创建任务的 ID
   */
  @PostMapping("/{id}/retry")
  public Result<String> retry(@PathVariable Long id) {
    Long taskId = adminTaskService.retry(id);
    return Result.success(String.valueOf(taskId));
  }
}
