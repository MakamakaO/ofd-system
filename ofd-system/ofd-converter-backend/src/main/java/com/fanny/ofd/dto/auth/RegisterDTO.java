package com.fanny.ofd.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
/**
 * 注册请求参数。
 */
public class RegisterDTO {

  /** 登录用户名。 */
  @NotBlank(message = "用户名不能为空")
  private String username;

  /** 注册明文密码。 */
  @NotBlank(message = "密码不能为空")
  private String password;

  /** 展示昵称。 */
  private String nickname;
  /** 邮箱。 */
  private String email;
  /** 手机号。 */
  private String phone;
}
