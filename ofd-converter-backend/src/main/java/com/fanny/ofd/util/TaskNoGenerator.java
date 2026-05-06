package com.fanny.ofd.util;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 任务编号生成器。
 *
 * <p>统一生成前后端展示和人工排查使用的可读任务号，
 * 避免任务相关 Service 分别维护各自的拼接规则。
 */
@Component
public class TaskNoGenerator {

  /**
   * 生成一个新的任务编号。
   *
   * @return 形如 TASK-时间戳-短UUID 的任务编号
   */
  public String generate() {
    return "TASK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
  }
}
