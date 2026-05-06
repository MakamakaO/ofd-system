package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.service.AdminTaskService;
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
public class AdminTaskServiceImpl implements AdminTaskService {

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private FileService fileService;

  @Resource
  private ConvertTaskQueueService convertTaskQueueService;

  @Resource
  private ConvertTaskExecutor convertTaskExecutor;

  @Override
  public IPage<ConvertTaskVO> pageList(AdminTaskQueryDTO queryDTO) {
    Page<ConvertTask> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<ConvertTask> wrapper = new LambdaQueryWrapper<ConvertTask>()
        .orderByDesc(ConvertTask::getSubmitTime);

    if (queryDTO.getUserId() != null) {
      wrapper.eq(ConvertTask::getUserId, queryDTO.getUserId());
    }

    if (queryDTO.getStatus() != null && !queryDTO.getStatus().isBlank()) {
      wrapper.eq(ConvertTask::getStatus, queryDTO.getStatus());
    }

    IPage<ConvertTask> taskPage = convertTaskMapper.selectPage(page, wrapper);

    Page<ConvertTaskVO> voPage = new Page<>();
    voPage.setCurrent(taskPage.getCurrent());
    voPage.setSize(taskPage.getSize());
    voPage.setTotal(taskPage.getTotal());
    voPage.setRecords(
        taskPage.getRecords().stream().map(this::buildVO).collect(Collectors.toList())
    );

    return voPage;
  }

  @Override
  public ConvertTaskVO getDetail(Long taskId) {
    ConvertTask task = convertTaskMapper.selectById(taskId);
    if (task == null) {
      throw new BusinessException("任务不存在");
    }

    return buildVO(task);
  }

  @Override
  public Long retry(Long taskId) {
    ConvertTask oldTask = convertTaskMapper.selectById(taskId);
    if (oldTask == null) {
      throw new BusinessException("任务不存在");
    }

    if (!TaskStatusConstant.FAILED.equals(oldTask.getStatus())) {
      throw new BusinessException("仅失败任务支持重试");
    }

    FileInfo sourceFile = fileService.getById(oldTask.getSourceFileId());
    if (sourceFile == null) {
      throw new BusinessException("源文件不存在，无法重试");
    }

    if (sourceFile.getExpireTime() != null && sourceFile.getExpireTime().isBefore(LocalDateTime.now())) {
      throw new BusinessException("源文件已过期，无法重试");
    }

    validateConvertPair(sourceFile.getFileExt(), oldTask.getTargetFormat());

    ConvertTask newTask = new ConvertTask();
    newTask.setTaskNo(generateTaskNo());
    newTask.setUserId(oldTask.getUserId());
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

  private ConvertTaskVO buildVO(ConvertTask task) {
    ConvertTaskVO vo = new ConvertTaskVO();
    BeanUtils.copyProperties(task, vo);

    String redisStatus = convertTaskQueueService.getStatus(task.getId());
    String redisProgress = convertTaskQueueService.getProgress(task.getId());

    if (redisStatus != null) {
      vo.setStatus(redisStatus);
    }
    if (redisProgress != null) {
      vo.setProgress(Integer.parseInt(redisProgress));
    }

    return vo;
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

  private String generateTaskNo() {
    return "TASK-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
  }
}
