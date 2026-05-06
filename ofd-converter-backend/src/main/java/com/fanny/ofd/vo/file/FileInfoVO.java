package com.fanny.ofd.vo.file;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class FileInfoVO {
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  private String originalName;
  private String storedName;
  private String fileUrl;
  private Long fileSize;
  private String fileExt;
  private String mimeType;
  private String fileCategory;
  private String storageProvider;
  private LocalDateTime uploadTime;
  private LocalDateTime expireTime;
}
