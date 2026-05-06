package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.config.UpdateFileExpireDaysDTO;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.vo.config.FileExpireConfigVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员系统配置接口。
 *
 * <p>当前主要维护全局文件保留天数这类平台级策略配置。
 */
@RestController
@RequestMapping("/admin/config")
public class AdminConfigController {

  @Resource
  private SysConfigService sysConfigService;

  /**
   * 获取全局文件保留天数配置。
   *
   * @return 文件保留策略视图对象
   */
  @GetMapping("/file-expire-days")
  public Result<FileExpireConfigVO> getFileExpireDays() {
    FileExpireConfigVO vo = new FileExpireConfigVO();
    vo.setDays(sysConfigService.getFileExpireDays());
    return Result.success(vo);
  }

  /**
   * 更新全局文件保留天数配置。
   *
   * @param dto 配置更新参数，当前只包含保留天数
   * @return 通用成功结果
   */
  @PutMapping("/file-expire-days")
  public Result<Void> updateFileExpireDays(@Valid @RequestBody UpdateFileExpireDaysDTO dto) {
    sysConfigService.updateFileExpireDays(dto.getDays());
    return Result.success();
  }
}
