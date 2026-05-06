package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("file_info")
public class FileInfo {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  private Long userId;
  private String originalName;
  private String storedName;
  private String bucketName;
  private String objectKey;
  private String fileUrl;
  private Long fileSize;
  private String fileExt;
  private String mimeType;
  private String fileCategory;
  private String storageProvider;
  private LocalDateTime uploadTime;
  private LocalDateTime expireTime;

  @TableLogic
  @TableField(fill = FieldFill.INSERT)
  private Integer isDeleted;
}