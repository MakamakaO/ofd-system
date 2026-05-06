package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.config.UpdateFileExpireDaysDTO;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.vo.config.FileExpireConfigVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/config")
public class AdminConfigController {

  @Resource
  private SysConfigService sysConfigService;

  @GetMapping("/file-expire-days")
  public Result<FileExpireConfigVO> getFileExpireDays() {
    FileExpireConfigVO vo = new FileExpireConfigVO();
    vo.setDays(sysConfigService.getFileExpireDays());
    return Result.success(vo);
  }

  @PutMapping("/file-expire-days")
  public Result<Void> updateFileExpireDays(@Valid @RequestBody UpdateFileExpireDaysDTO dto) {
    sysConfigService.updateFileExpireDays(dto.getDays());
    return Result.success();
  }
}
