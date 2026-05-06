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

/**
 * 转换历史接口。
 *
 * <p>用于展示用户已经提交过的转换记录，并提供历史删除能力。
 */
@RestController
@RequestMapping("/record")
public class ConvertRecordController {

  @Resource
  private ConvertRecordService convertRecordService;

  /**
   * 分页查询当前用户历史记录。
   *
   * @param queryDTO 查询条件，包含转换状态、源格式、目标格式和分页参数
   * @param userDetails 当前登录用户
   * @return 历史记录分页结果
   */
  @GetMapping("/list")
  public Result<IPage<ConvertRecordVO>> list(ConvertRecordQueryDTO queryDTO,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    return Result.success(convertRecordService.pageList(queryDTO, userDetails.getUserId()));
  }

  /**
   * 删除历史记录。
   *
   * <p>删除历史时会联动删除结果文件，但会保留任务本身，便于审计和问题排查。
   *
   * @param id 历史记录 ID
   * @param userDetails 当前登录用户
   * @return 通用成功结果
   */
  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id,
      @AuthenticationPrincipal CustomUserDetails userDetails) {
    convertRecordService.deleteById(id, userDetails.getUserId());
    return Result.success();
  }
}
