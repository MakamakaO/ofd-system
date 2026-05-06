package com.fanny.ofd.vo.task;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConvertRecordVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long resultFileId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long taskId;

  private String sourceName;
  private String sourceFormat;
  private String targetFormat;
  private Long fileSize;
  private String convertStatus;
  private Integer downloadCount;
  private LocalDateTime createTime;
}
