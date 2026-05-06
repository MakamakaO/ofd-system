package com.fanny.ofd.task;

import com.fanny.ofd.common.constant.RedisKeyConstant;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ConvertTaskQueueService {

  @Resource
  private StringRedisTemplate stringRedisTemplate;

  public void enqueue(Long taskId) {
    // Redis 队列目前主要用于保留“任务已进入处理链路”的痕迹，便于后续扩展消费者模型。
    stringRedisTemplate.opsForList().rightPush(
        RedisKeyConstant.CONVERT_TASK_QUEUE,
        String.valueOf(taskId)
    );
  }

  /**
   * 将新任务标记为等待执行并写入队列。
   *
   * <p>该方法用于统一任务提交和任务重试时的初始 Redis 状态写入，
   * 避免多个 Service 重复设置 WAITING + 0%。
   *
   * @param taskId 新建任务 ID
   */
  public void markWaiting(Long taskId) {
    enqueue(taskId);
    setStatus(taskId, "WAITING");
    setProgress(taskId, 0);
  }

  public String dequeue() {
    return stringRedisTemplate.opsForList().leftPop(RedisKeyConstant.CONVERT_TASK_QUEUE);
  }

  public void setProgress(Long taskId, Integer progress) {
    // 任务实时进度保存在 Redis，前端轮询时优先读这里，而不是只看数据库里的最终状态。
    stringRedisTemplate.opsForValue().set(
        RedisKeyConstant.CONVERT_TASK_PROGRESS_PREFIX + taskId,
        String.valueOf(progress)
    );
  }

  public void setStatus(Long taskId, String status) {
    stringRedisTemplate.opsForValue().set(
        RedisKeyConstant.CONVERT_TASK_STATUS_PREFIX + taskId,
        status
    );
  }

  public String getProgress(Long taskId) {
    return stringRedisTemplate.opsForValue().get(
        RedisKeyConstant.CONVERT_TASK_PROGRESS_PREFIX + taskId
    );
  }

  public String getStatus(Long taskId) {
    return stringRedisTemplate.opsForValue().get(
        RedisKeyConstant.CONVERT_TASK_STATUS_PREFIX + taskId
    );
  }
}
