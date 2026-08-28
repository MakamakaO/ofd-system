package com.fanny.ofd.vo.file;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

import java.time.LocalDateTime;

@Data
/**
 * 文件信息视图对象。
 *
 * <p>用于文件中心、转换页和后台文件管理页展示。
 */
public class FileInfoVO {
  @JsonSerialize(using = ToStringSerializer.class)
  private Long userId;

  @JsonSerialize(using = ToStringSerializer.class)
  private Long id;

  /** 原始文件名。 */
  private String originalName;
  /** 存储层文件名。 */
  private String storedName;
  /** 文件访问地址。 */
  private String fileUrl;
  /** 文件体积，单位字节。 */
  private Long fileSize;
  /** 文件扩展名。 */
  private String fileExt;
  /** MIME 类型。 */
  private String mimeType;
  /** 文件分类，如 SOURCE、RESULT。 */
  private String fileCategory;
  /** 存储提供商。 */
  private String storageProvider;
  /** 上传时间。 */
  private LocalDateTime uploadTime;
  /** 过期时间。 */
  private LocalDateTime expireTime;
}
