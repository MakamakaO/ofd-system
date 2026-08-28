package com.fanny.ofd.vo.admin;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
/**
 * 管理端用户列表项。
 */
public class AdminUserVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /** 登录用户名。 */
  private String username;
  /** 展示昵称。 */
  private String nickname;
  /** 邮箱。 */
  private String email;
  /** 手机号。 */
  private String phone;
  /** 角色标识。 */
  private String role;
  /** 用户状态，1 启用，0 禁用。 */
  private Integer status;
  /** 最近一次登录时间。 */
  private LocalDateTime lastLoginTime;
  /** 账号创建时间。 */
  private LocalDateTime createTime;
}
