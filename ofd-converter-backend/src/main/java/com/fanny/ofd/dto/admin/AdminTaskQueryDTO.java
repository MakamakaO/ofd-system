package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class AdminTaskQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;

  private Long userId;
  private String status;
}
