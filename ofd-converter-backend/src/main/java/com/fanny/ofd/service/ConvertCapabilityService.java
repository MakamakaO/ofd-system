package com.fanny.ofd.service;

/**
 * 转换能力判定服务。
 *
 * <p>统一维护系统当前真正开放的源格式 -> 目标格式组合，
 * 供用户端提交任务、用户端重试、管理员重试等入口复用。
 */
public interface ConvertCapabilityService {

  /**
   * 判断指定的转换组合当前是否受支持。
   *
   * @param sourceFormat 源文件格式
   * @param targetFormat 目标文件格式
   * @return 是否支持该转换组合
   */
  boolean isSupported(String sourceFormat, String targetFormat);

  /**
   * 校验指定转换组合，如果当前不支持则抛出业务异常。
   *
   * @param sourceFormat 源文件格式
   * @param targetFormat 目标文件格式
   */
  void validate(String sourceFormat, String targetFormat);
}
