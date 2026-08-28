package com.fanny.ofd.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.service.AdminFileService;
import com.fanny.ofd.vo.file.FileInfoVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员文件管理接口。
 *
 * <p>用于按全站视角查询文件并执行删除操作。
 */
@RestController
@RequestMapping("/admin/files")
public class AdminFileController {

  @Resource
  private AdminFileService adminFileService;

  /**
   * 分页查询全站文件。
   *
   * @param queryDTO 查询条件，包含用户、文件分类、格式和分页参数
   * @return 后台文件列表分页结果
   */
  @GetMapping
  public Result<IPage<FileInfoVO>> list(AdminFileQueryDTO queryDTO) {
    return Result.success(adminFileService.pageList(queryDTO));
  }

  /**
   * 删除指定文件。
   *
   * @param id 文件 ID
   * @return 通用成功结果
   */
  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    adminFileService.deleteById(id);
    return Result.success();
  }
}
