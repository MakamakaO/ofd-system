package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("convert_task")
public class ConvertTask {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  private String taskNo;
  private Long userId;
  private Long sourceFileId;
  private Long resultFileId;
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