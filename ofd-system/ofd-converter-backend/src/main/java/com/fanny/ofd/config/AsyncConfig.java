package com.fanny.ofd.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步线程池配置。
 *
 * <p>系统把“任务调度执行”和“真实文档转换”拆成两个线程池，
 * 避免转换库阻塞时拖垮整条任务提交流程。
 */
@Configuration
@EnableAsync
public class AsyncConfig {

  /**
   * 任务执行线程池。
   *
   * <p>负责异步触发任务主流程，例如出队、更新状态、保存结果等。
   */
  @Bean("taskExecutor")
  public Executor taskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(4);
    executor.setMaxPoolSize(8);
    executor.setQueueCapacity(200);
    executor.setKeepAliveSeconds(60);
    executor.setThreadNamePrefix("convert-task-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
    executor.initialize();
    return executor;
  }

  /**
   * 文档真实转换线程池。
   *
   * <p>转换库调用可能耗时较长，因此单独隔离，避免与普通任务调度线程互相抢占。
   */
  @Bean("convertExecutor")
  public Executor convertExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(2);
    executor.setQueueCapacity(20);
    executor.setKeepAliveSeconds(60);
    executor.setThreadNamePrefix("ofd-convert-");
    executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
    executor.initialize();
    return executor;
  }
}
