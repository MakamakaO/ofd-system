package com.fanny.ofd.vo.auth;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginVO {
  private String token;
  private String tokenType;
  private Long expiresAt;
}
