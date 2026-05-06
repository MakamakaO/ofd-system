package com.fanny.ofd.vo.task;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
/**
 * 转换历史列表项。
 */
public class ConvertRecordVO {

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /** 结果文件 ID；无结果文件时可能为空。 */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long resultFileId;

  /** 关联任务 ID。 */
  @JsonSerialize(using = ToStringSerializer.class)
  private Long taskId;

  /** 源文件名称快照。 */
  private String sourceName;
  /** 源文件格式。 */
  private String sourceFormat;
  /** 目标格式。 */
  private String targetFormat;
  /** 源文件大小。 */
  private Long fileSize;
  /** 转换状态。 */
  private String convertStatus;
  /** 结果下载次数。 */
  private Integer downloadCount;
  /** 历史记录创建时间。 */
  private LocalDateTime createTime;
}
