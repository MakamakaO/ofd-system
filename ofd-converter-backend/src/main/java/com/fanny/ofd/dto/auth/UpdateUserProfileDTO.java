package com.fanny.ofd.dto.auth;

import lombok.Data;

@Data
public class UpdateUserProfileDTO {
  private String nickname;
  private String email;
  private String phone;
}
