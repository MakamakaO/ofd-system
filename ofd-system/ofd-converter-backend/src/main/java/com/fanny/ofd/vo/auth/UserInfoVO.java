package com.fanny.ofd.vo.auth;

import lombok.Data;

@Data
/**
 * 当前用户信息视图对象。
 */
public class UserInfoVO {
  /** 用户 ID。 */
  private Long id;
  /** 登录用户名。 */
  private String username;
  /** 昵称。 */
  private String nickname;
  /** 邮箱。 */
  private String email;
  /** 手机号。 */
  private String phone;
  /** 角色标识。 */
  private String role;
}
