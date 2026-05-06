package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.task.ConvertTaskQueryDTO;
import com.fanny.ofd.dto.task.SubmitConvertTaskDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.service.ConvertTaskService;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.task.ConvertTaskExecutor;
import com.fanny.ofd.task.ConvertTaskQueueService;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ConvertTaskServiceImpl implements ConvertTaskService {

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private FileService fileService;

  @Resource
  private ConvertTaskQueueService convertTaskQueueService;

  @Resource
  private ConvertTaskExecutor convertTaskExecutor;

  @Override
  public Long submitTask(SubmitConvertTaskDTO dto, Long userId) {
    FileInfo sourceFile = fileService.getById(dto.getSourceFileId());
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    if (!sourceFile.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权操作该文件");
    }

    validateConvertPair(sourceFile.getFileExt(), dto.getTargetFormat());

    ConvertTask task = new ConvertTask();
    task.setTaskNo(generateTaskNo());
    task.setUserId(userId);
    task.setSourceFileId(dto.getSourceFileId());
    task.setSourceFormat(sourceFile.getFileExt());
    task.setTargetFormat(dto.getTargetFormat().toLowerCase());
    task.setStatus(TaskStatusConstant.WAITING);
    task.setProgress(0);
    task.setRetryCount(0);
    task.setSubmitTime(LocalDateTime.now());

    convertTaskMapper.insert(task);

    convertTaskQueueService.enqueue(task.getId());
    convertTaskQueueService.setStatus(task.getId(), TaskStatusConstant.WAITING);
    convertTaskQueueService.setProgress(task.getId(), 0);

    convertTaskExecutor.execute(task.getId());

    return task.getId();
  }

  @Override
  public Long retryTask(Long taskId, Long userId) {
    ConvertTask oldTask = convertTaskMapper.selectById(taskId);
    if (oldTask == null) {
      throw new BusinessException("任务不存在");
    }

    if (!oldTask.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权操作该任务");
    }

    if (!TaskStatusConstant.FAILED.equals(oldTask.getStatus())) {
      throw new BusinessException("仅失败任务支持重试");
    }

    FileInfo sourceFile = fileService.getById(oldTask.getSourceFileId());
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在，无法重试");
    }

    if (!sourceFile.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权操作该源文件");
    }

    if (sourceFile.getExpireTime() != null && sourceFile.getExpireTime().isBefore(LocalDateTime.now())) {
      throw new BusinessException("源文件已过期，无法重试");
    }

    validateConvertPair(sourceFile.getFileExt(), oldTask.getTargetFormat());

    ConvertTask newTask = new ConvertTask();
    newTask.setTaskNo(generateTaskNo());
    newTask.setUserId(userId);
    newTask.setSourceFileId(sourceFile.getId());
    newTask.setSourceFormat(sourceFile.getFileExt());
    newTask.setTargetFormat(oldTask.getTargetFormat());
    newTask.setStatus(TaskStatusConstant.WAITING);
    newTask.setProgress(0);
    newTask.setRetryCount(0);
    newTask.setSubmitTime(LocalDateTime.now());

    convertTaskMapper.insert(newTask);

    convertTaskQueueService.enqueue(newTask.getId());
    convertTaskQueueService.setStatus(newTask.getId(), TaskStatusConstant.WAITING);
    convertTaskQueueService.setProgress(newTask.getId(), 0);

    convertTaskExecutor.execute(newTask.getId());

    return newTask.getId();
  }

  @Override
  public IPage<ConvertTaskVO> pageList(ConvertTaskQueryDTO queryDTO, Long userId) {
    Page<ConvertTask> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<ConvertTask> wrapper = new LambdaQueryWrapper<ConvertTask>()
        .eq(ConvertTask::getUserId, userId)
        .orderByDesc(ConvertTask::getSubmitTime);

    if (queryDTO.getStatus() != null && !queryDTO.getStatus().isBlank()) {
      wrapper.eq(ConvertTask::getStatus, queryDTO.getStatus());
    }

    IPage<ConvertTask> taskPage = convertTaskMapper.selectPage(page, wrapper);

    Page<ConvertTaskVO> voPage = new Page<>();
    voPage.setCurrent(taskPage.getCurrent());
    voPage.setSize(taskPage.getSize());
    voPage.setTotal(taskPage.getTotal());
    voPage.setRecords(
        taskPage.getRecords().stream().map(item -> {
              ConvertTaskVO vo = new ConvertTaskVO();
              BeanUtils.copyProperties(item, vo);

              String redisStatus = convertTaskQueueService.getStatus(item.getId());
              String redisProgress = convertTaskQueueService.getProgress(item.getId());

              if (redisStatus != null) {
                vo.setStatus(redisStatus);
              }

              if (redisProgress != null) {
                vo.setProgress(Integer.parseInt(redisProgress));
              }

              return vo;
            }).collect(Collectors.toList())
    );

    return voPage;
  }

  @Override
  public ConvertTaskVO getDetail(Long taskId, Long userId) {
    ConvertTask task = convertTaskMapper.selectById(taskId);
    if (task == null) {
      throw new BusinessException("任务不存在");
    }
    if (!task.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权查看该任务");
    }

    ConvertTaskVO vo = new ConvertTaskVO();
    BeanUtils.copyProperties(task, vo);

    String redisStatus = convertTaskQueueService.getStatus(taskId);
    String redisProgress = convertTaskQueueService.getProgress(taskId);

    if (redisStatus != null) {
      vo.setStatus(redisStatus);
    }
    if (redisProgress != null) {
      vo.setProgress(Integer.parseInt(redisProgress));
    }

    return vo;
  }

  @Override
  public ConvertTask getById(Long taskId) {
    return convertTaskMapper.selectById(taskId);
  }

  @Override
  public void updateById(ConvertTask task) {
    convertTaskMapper.updateById(task);
  }

  private String generateTaskNo() {
    return "TASK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
  }

  private void validateConvertPair(String sourceFormat, String targetFormat) {
    String source = sourceFormat == null ? "" : sourceFormat.toLowerCase();
    String target = targetFormat == null ? "" : targetFormat.toLowerCase();

    boolean supported =
        ("ofd".equals(source) && "pdf".equals(target))
            || ("ofd".equals(source) && "png".equals(target))
            || ("ofd".equals(source) && "jpg".equals(target))
            || ("ofd".equals(source) && "txt".equals(target))
            || ("pdf".equals(source) && "ofd".equals(target))
            || ("pdf".equals(source) && "png".equals(target))
            || ("pdf".equals(source) && "jpg".equals(target))
            || ("pdf".equals(source) && "txt".equals(target));

    if (!supported) {
      throw new BusinessException("当前暂不支持该转换类型：" + source + " -> " + target);
    }
  }

}
