package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.task.ConvertRecordQueryDTO;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.vo.task.ConvertRecordVO;
import jakarta.annotation.Resource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/record")
public class ConvertRecordController {

  @Resource
  private ConvertRecordService convertRecordService;

  @GetMapping("/list")
  public Result<IPage<ConvertRecordVO>> list(ConvertRecordQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertRecordService.pageList(queryDTO, userDetails.getUserId()));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    convertRecordService.deleteById(id, userDetails.getUserId());
    return Result.success();
  }
}