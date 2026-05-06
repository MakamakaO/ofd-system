package com.fanny.ofd.vo.task;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ConvertTaskVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String taskNo;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long sourceFileId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long resultFileId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;


  private String sourceFormat;
  private String targetFormat;
  private String status;
  private Integer progress;
  private String failReason;
  private Integer retryCount;
  private LocalDateTime submitTime;
  private LocalDateTime startTime;
  private LocalDateTime finishTime;
}
