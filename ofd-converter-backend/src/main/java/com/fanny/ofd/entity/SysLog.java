package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_log")
public class SysLog {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  private Long userId;
  private String username;
  private String module;
  private String operationType;
  private String requestUri;
  private String requestMethod;
  private String ip;
  private String status;
  private String message;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;
}