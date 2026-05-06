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
    stringRedisTemplate.opsForList().rightPush(
        RedisKeyConstant.CONVERT_TASK_QUEUE,
        String.valueOf(taskId)
    );
  }

  public String dequeue() {
    return stringRedisTemplate.opsForList().leftPop(RedisKeyConstant.CONVERT_TASK_QUEUE);
  }

  public void setProgress(Long taskId, Integer progress) {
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