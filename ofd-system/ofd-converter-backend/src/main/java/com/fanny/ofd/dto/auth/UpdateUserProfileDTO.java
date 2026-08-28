package com.fanny.ofd.dto.auth;

import lombok.Data;

@Data
/**
 * 当前用户资料更新参数。
 *
 * <p>只允许修改基础资料，不允许通过该接口修改角色、状态或密码。
 */
public class UpdateUserProfileDTO {
  /** 新昵称。 */
  private String nickname;
  /** 新邮箱。 */
  private String email;
  /** 新手机号。 */
  private String phone;
}
