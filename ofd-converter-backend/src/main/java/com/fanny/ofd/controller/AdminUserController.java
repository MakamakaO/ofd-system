package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.service.AdminUserService;
import com.fanny.ofd.vo.admin.AdminUserVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

  @Resource
  private AdminUserService adminUserService;

  @GetMapping
  public Result<IPage<AdminUserVO>> list(AdminUserQueryDTO queryDTO) {
    return Result.success(adminUserService.pageList(queryDTO));
  }

  @PutMapping("/{id}/enable")
  public Result<Void> enable(@PathVariable Long id) {
    adminUserService.enable(id);
    return Result.success();
  }

  @PutMapping("/{id}/disable")
  public Result<Void> disable(@PathVariable Long id) {
    adminUserService.disable(id);
    return Result.success();
  }
}
