package com.fanny.ofd.dto.file;

import lombok.Data;

@Data
public class FileQueryDTO {
  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String fileCategory;
  private String fileExt;
}