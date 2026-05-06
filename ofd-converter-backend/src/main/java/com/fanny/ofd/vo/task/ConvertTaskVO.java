package com.fanny.ofd.vo.task;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
/**
 * 转换任务视图对象。
 *
 * <p>用户端和管理端都复用该结构，并可能在返回前叠加 Redis 实时状态。
 */
public class ConvertTaskVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /** 可读任务编号。 */
  private String taskNo;

  /** 源文件 ID。 */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long sourceFileId;

  /** 结果文件 ID。 */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long resultFileId;

  /** 任务所属用户 ID。 */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  /** 源文件格式。 */
  private String sourceFormat;
  /** 目标文件格式。 */
  private String targetFormat;
  /** 任务状态。 */
  private String status;
  /** 当前进度。 */
  private Integer progress;
  /** 失败原因。 */
  private String failReason;
  /** 重试次数。 */
  private Integer retryCount;
  /** 提交时间。 */
  private LocalDateTime submitTime;
  /** 开始执行时间。 */
  private LocalDateTime startTime;
  /** 完成时间。 */
  private LocalDateTime finishTime;
}
