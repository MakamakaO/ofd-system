package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("convert_record")
public class ConvertRecord {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  private Long userId;
  private Long taskId;
  private String sourceName;
  private String sourceFormat;
  private String targetFormat;
  private Long fileSize;
  private String convertStatus;
  private Integer downloadCount;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableLogic
  @TableField(fill = FieldFill.INSERT)
  private Integer isDeleted;
}