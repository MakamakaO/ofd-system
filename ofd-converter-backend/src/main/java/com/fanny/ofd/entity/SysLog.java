package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_log")
/**
 * 系统日志实体。
 *
 * <p>当前更多是审计日志预留结构，用于记录用户操作与请求结果。
 */
public class SysLog {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 操作用户 ID。 */
  private Long userId;
  /** 操作用户名快照。 */
  private String username;
  /** 业务模块名称。 */
  private String module;
  /** 操作类型，如查询、删除、登录。 */
  private String operationType;
  /** 请求 URI。 */
  private String requestUri;
  /** HTTP 请求方法。 */
  private String requestMethod;
  /** 操作来源 IP。 */
  private String ip;
  /** 处理结果状态。 */
  private String status;
  /** 附加日志说明或错误消息。 */
  private String message;

  /** 日志创建时间。 */
  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;
}
