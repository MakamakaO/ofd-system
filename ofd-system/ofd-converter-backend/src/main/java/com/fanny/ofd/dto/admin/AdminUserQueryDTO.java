package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
/**
 * 管理员用户列表查询参数。
 */
public class AdminUserQueryDTO {

  /** 页码，从 1 开始。 */
  private Integer pageNum = 1;
  /** 每页条数。 */
  private Integer pageSize = 10;

  /** 用户名或昵称关键词。 */
  private String keyword;
  /** 用户状态，1 启用，0 禁用。 */
  private Integer status;
}
