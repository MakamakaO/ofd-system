package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.service.AdminUserService;
import com.fanny.ofd.vo.admin.AdminUserVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员用户管理接口。
 *
 * <p>用于查询平台用户列表，并对普通用户执行启用/禁用操作。
 */
@RestController
@RequestMapping("/admin/users")
public class AdminUserController {

  @Resource
  private AdminUserService adminUserService;

  /**
   * 分页查询用户列表。
   *
   * @param queryDTO 查询条件，包含关键词、状态和分页参数
   * @return 后台用户列表分页结果
   */
  @GetMapping
  public Result<IPage<AdminUserVO>> list(AdminUserQueryDTO queryDTO) {
    return Result.success(adminUserService.pageList(queryDTO));
  }

  /**
   * 启用指定用户。
   *
   * @param id 用户 ID
   * @return 通用成功结果
   */
  @PutMapping("/{id}/enable")
  public Result<Void> enable(@PathVariable Long id) {
    adminUserService.enable(id);
    return Result.success();
  }

  /**
   * 禁用指定用户。
   *
   * @param id 用户 ID
   * @return 通用成功结果
   */
  @PutMapping("/{id}/disable")
  public Result<Void> disable(@PathVariable Long id) {
    adminUserService.disable(id);
    return Result.success();
  }
}
