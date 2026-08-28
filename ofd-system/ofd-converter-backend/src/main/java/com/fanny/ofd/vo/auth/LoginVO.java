package com.fanny.ofd.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
/**
 * 登录结果视图对象。
 */
public class LoginVO {
  /** JWT token。 */
  private String token;
  /** token 类型，通常为 Bearer。 */
  private String tokenType;
  /** token 绝对过期时间戳，毫秒。 */
  private Long expiresAt;
}
