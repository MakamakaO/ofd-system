package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("convert_task")
/**
 * 转换任务实体。
 *
 * <p>描述一次真实的转换执行过程，是任务状态推进和结果文件关联的核心载体。
 */
public class ConvertTask {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 可读任务编号，用于前后端展示和人工排查。 */
  private String taskNo;
  /** 发起任务的用户 ID。 */
  private Long userId;
  /** 源文件 ID。 */
  private Long sourceFileId;
  /** 结果文件 ID；未成功生成结果时可能为空。 */
  private Long resultFileId;
  /** 源文件格式。 */
  private String sourceFormat;
  /** 目标文件格式。 */
  private String targetFormat;
  /** 任务状态，如 WAITING、PROCESSING、SUCCESS、FAILED。 */
  private String status;
  /** 当前进度百分比。 */
  private Integer progress;
  /** 失败原因，仅在失败任务中有意义。 */
  private String failReason;
  /** 当前任务已经重试的次数。 */
  private Integer retryCount;
  /** 任务提交时间。 */
  private LocalDateTime submitTime;
  /** 任务开始执行时间。 */
  private LocalDateTime startTime;
  /** 任务结束时间，成功或失败都会落值。 */
  private LocalDateTime finishTime;
}
