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
import com.fanny.ofd.service.ConvertCapabilityService;
import com.fanny.ofd.service.ConvertTaskService;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.task.ConvertTaskExecutor;
import com.fanny.ofd.task.ConvertTaskQueueService;
import com.fanny.ofd.util.TaskNoGenerator;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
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

  @Resource
  private ConvertCapabilityService convertCapabilityService;

  @Resource
  private TaskNoGenerator taskNoGenerator;

  @Override
  public Long submitTask(SubmitConvertTaskDTO dto, Long userId) {
    FileInfo sourceFile = fileService.getById(dto.getSourceFileId());
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在");
    }

    if (!sourceFile.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权操作该文件");
    }

    // 提交前先做一次格式对校验，避免把不支持的任务推进异步执行链路。
    convertCapabilityService.validate(sourceFile.getFileExt(), dto.getTargetFormat());

    ConvertTask task = new ConvertTask();
    task.setTaskNo(taskNoGenerator.generate());
    task.setUserId(userId);
    task.setSourceFileId(dto.getSourceFileId());
    task.setSourceFormat(sourceFile.getFileExt());
    task.setTargetFormat(dto.getTargetFormat().toLowerCase());
    task.setStatus(TaskStatusConstant.WAITING);
    task.setProgress(0);
    task.setRetryCount(0);
    task.setSubmitTime(LocalDateTime.now());

    convertTaskMapper.insert(task);

    convertTaskQueueService.markWaiting(task.getId());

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

    // 重试时重新校验源文件和目标格式，防止历史任务与当前能力集不一致。
    convertCapabilityService.validate(sourceFile.getFileExt(), oldTask.getTargetFormat());

    ConvertTask newTask = new ConvertTask();
    newTask.setTaskNo(taskNoGenerator.generate());
    newTask.setUserId(userId);
    newTask.setSourceFileId(sourceFile.getId());
    newTask.setSourceFormat(sourceFile.getFileExt());
    newTask.setTargetFormat(oldTask.getTargetFormat());
    newTask.setStatus(TaskStatusConstant.WAITING);
    newTask.setProgress(0);
    newTask.setRetryCount(0);
    newTask.setSubmitTime(LocalDateTime.now());

    convertTaskMapper.insert(newTask);

    convertTaskQueueService.markWaiting(newTask.getId());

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
}
