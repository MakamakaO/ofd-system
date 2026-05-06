package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user")
/**
 * 系统用户实体。
 *
 * <p>同时承载普通用户和管理员账号信息。
 */
public class SysUser {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 登录用户名。 */
  private String username;
  /** BCrypt 加密后的密码。 */
  private String password;
  /** 显示昵称。 */
  private String nickname;
  /** 邮箱。 */
  private String email;
  /** 手机号。 */
  private String phone;
  /** 角色标识，如 USER、ADMIN。 */
  private String role;
  /** 账号状态，1 为启用，0 为禁用。 */
  private Integer status;
  /** 最近一次登录时间。 */
  private LocalDateTime lastLoginTime;

  /** 创建时间。 */
  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  /** 更新时间。 */
  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  /** 逻辑删除标记。 */
  @TableLogic
  @TableField(fill = FieldFill.INSERT)
  private Integer isDeleted;
}
