package com.fanny.ofd.vo.config;

import lombok.Data;

@Data
/**
 * 文件保留策略视图对象。
 */
public class FileExpireConfigVO {

  /** 全局统一文件保留天数。 */
  private Integer days;
}
