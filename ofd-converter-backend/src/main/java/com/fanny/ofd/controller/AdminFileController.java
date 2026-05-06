package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.service.AdminFileService;
import com.fanny.ofd.vo.file.FileInfoVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/files")
public class AdminFileController {

  @Resource
  private AdminFileService adminFileService;

  @GetMapping
  public Result<IPage<FileInfoVO>> list(AdminFileQueryDTO queryDTO) {
    return Result.success(adminFileService.pageList(queryDTO));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    adminFileService.deleteById(id);
    return Result.success();
  }
}
