package com.fanny.ofd.dto.task;

import lombok.Data;

@Data
public class ConvertTaskQueryDTO {
  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String status;
}