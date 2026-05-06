package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.task.ConvertTaskQueryDTO;
import com.fanny.ofd.dto.task.SubmitConvertTaskDTO;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.ConvertTaskService;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 用户转换任务接口。
 *
 * <p>面向普通用户，提供提交转换、失败重试、分页查询和详情查看能力。
 */
@RestController
@RequestMapping("/task")
public class ConvertTaskController {

  @Resource
  private ConvertTaskService convertTaskService;

  /**
   * 提交新的转换任务。
   *
   * @param dto 任务提交参数，包含源文件 ID 和目标格式
   * @param userDetails 当前登录用户
   * @return 新任务 ID 的字符串形式，前端据此轮询任务状态
   */
  @PostMapping("/submit")
  public Result<String> submit(@Valid @RequestBody SubmitConvertTaskDTO dto,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    Long taskId = convertTaskService.submitTask(dto, userDetails.getUserId());
    return Result.success(String.valueOf(taskId));
  }

  /**
   * 重试失败任务。
   *
   * @param id 原任务 ID
   * @param userDetails 当前登录用户
   * @return 新创建任务的 ID，失败重试不会复用旧任务记录
   */
  @PostMapping("/{id}/retry")
  public Result<String> retry(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    Long taskId = convertTaskService.retryTask(id, userDetails.getUserId());
    return Result.success(String.valueOf(taskId));
  }

  /**
   * 分页查询当前用户任务。
   *
   * @param queryDTO 查询条件，包含状态、分页和格式过滤
   * @param userDetails 当前登录用户
   * @return 当前用户任务分页结果
   */
  @GetMapping("/list")
  public Result<IPage<ConvertTaskVO>> list(ConvertTaskQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertTaskService.pageList(queryDTO, userDetails.getUserId()));
  }

  /**
   * 查询任务详情。
   *
   * @param id 任务 ID
   * @param userDetails 当前登录用户
   * @return 任务详情，包括状态、进度和结果文件关联信息
   */
  @GetMapping("/{id}")
  public Result<ConvertTaskVO> detail(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertTaskService.getDetail(id, userDetails.getUserId()));
  }
}
