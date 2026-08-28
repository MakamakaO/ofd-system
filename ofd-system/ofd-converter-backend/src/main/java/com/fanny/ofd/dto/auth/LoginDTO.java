package com.fanny.ofd.dto.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
/**
 * 登录请求参数。
 */
public class LoginDTO {

  /** 登录用户名。 */
  @NotBlank(message = "用户名不能为空")
  private String username;

  /** 明文密码，由后端统一校验并加密比对。 */
  @NotBlank(message = "密码不能为空")
  private String password;
}
