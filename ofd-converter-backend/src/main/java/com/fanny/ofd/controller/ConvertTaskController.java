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

@RestController
@RequestMapping("/task")
public class ConvertTaskController {

  @Resource
  private ConvertTaskService convertTaskService;

  @PostMapping("/submit")
  public Result<String> submit(@Valid @RequestBody SubmitConvertTaskDTO dto,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    Long taskId = convertTaskService.submitTask(dto, userDetails.getUserId());
    return Result.success(String.valueOf(taskId));
  }

  @PostMapping("/{id}/retry")
  public Result<String> retry(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    Long taskId = convertTaskService.retryTask(id, userDetails.getUserId());
    return Result.success(String.valueOf(taskId));
  }

  @GetMapping("/list")
  public Result<IPage<ConvertTaskVO>> list(ConvertTaskQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertTaskService.pageList(queryDTO, userDetails.getUserId()));
  }

  @GetMapping("/{id}")
  public Result<ConvertTaskVO> detail(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertTaskService.getDetail(id, userDetails.getUserId()));
  }
}