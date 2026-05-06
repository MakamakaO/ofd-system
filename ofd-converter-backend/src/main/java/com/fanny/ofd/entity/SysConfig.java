package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_config")
/**
 * 系统配置实体。
 *
 * <p>用于保存平台级动态配置，例如文件保留天数。
 */
public class SysConfig {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 配置项键名。 */
  private String configKey;
  /** 配置项值。 */
  private String configValue;
  /** 配置项说明。 */
  private String remark;

  /** 配置项最后更新时间。 */
  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;
}
