package com.fanny.ofd.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("file_info")
/**
 * 文件元数据实体。
 *
 * <p>统一描述源文件和结果文件在对象存储中的定位信息与业务属性。
 */
public class FileInfo {

  @TableId(type = IdType.ASSIGN_ID)
  private Long id;

  /** 文件所属用户 ID。 */
  private Long userId;
  /** 上传时的原始文件名。 */
  private String originalName;
  /** 存储层使用的重命名文件名。 */
  private String storedName;
  /** 存储桶名称。 */
  private String bucketName;
  /** 对象存储中的对象键。 */
  private String objectKey;
  /** 对外访问或下载使用的文件 URL。 */
  private String fileUrl;
  /** 文件大小，单位字节。 */
  private Long fileSize;
  /** 文件扩展名。 */
  private String fileExt;
  /** MIME 类型。 */
  private String mimeType;
  /** 文件分类，例如 SOURCE、RESULT。 */
  private String fileCategory;
  /** 存储提供商标识，当前主要为 R2。 */
  private String storageProvider;
  /** 文件上传完成时间。 */
  private LocalDateTime uploadTime;
  /** 文件过期时间，到期后清理任务会回收对象。 */
  private LocalDateTime expireTime;

  /** 逻辑删除标记。 */
  @TableLogic
  @TableField(fill = FieldFill.INSERT)
  private Integer isDeleted;
}
