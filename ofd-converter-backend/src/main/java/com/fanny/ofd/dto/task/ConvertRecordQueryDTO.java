package com.fanny.ofd.dto.task;

import lombok.Data;

@Data
public class ConvertRecordQueryDTO {
  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String convertStatus;
  private String sourceFormat;
  private String targetFormat;
}