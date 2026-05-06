package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("convert_record")
/**
 * 转换历史记录实体。
 *
 * <p>用于记录用户可见的转换历史视图，不直接承载任务实时状态。
 */
public class ConvertRecord {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 发起转换的用户 ID。 */
  private Long userId;
  /** 关联的任务 ID。 */
  private Long taskId;
  /** 源文件展示名称，保留历史快照避免文件名后续变化。 */
  private String sourceName;
  /** 源文件格式，例如 ofd、pdf。 */
  private String sourceFormat;
  /** 目标文件格式，例如 pdf、png、txt。 */
  private String targetFormat;
  /** 提交转换时记录的源文件体积。 */
  private Long fileSize;
  /** 历史记录中的转换结果状态，通常与任务最终状态保持一致。 */
  private String convertStatus;
  /** 结果文件下载次数统计。 */
  private Integer downloadCount;

  /** 历史记录创建时间。 */
  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /** 逻辑删除标记，0 表示有效，1 表示已删除。 */
  @TableLogic
  @TableField(fill = FieldFill.INSERT)
  private Integer isDeleted;
}
