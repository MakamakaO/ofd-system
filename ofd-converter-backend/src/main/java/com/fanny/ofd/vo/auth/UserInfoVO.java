package com.fanny.ofd.vo.auth;

import lombok.Data;

@Data
public class UserInfoVO {
  private Long id;
  private String username;
  private String nickname;
  private String email;
  private String phone;
  private String role;
}