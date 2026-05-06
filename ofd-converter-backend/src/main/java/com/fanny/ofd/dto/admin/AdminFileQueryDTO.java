package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class AdminFileQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;

  private Long userId;
  private String fileCategory;
  private String fileExt;
}
