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
import com.fanny.ofd.service.ConvertCapabilityService;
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
public class AdminTaskServiceImpl implements AdminTaskService {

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
        // 管理端列表也复用同一个 VO，并在 buildVO 时补上 Redis 中的实时状态覆盖。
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

    // 管理员重试和用户重试走同一套格式约束，避免后台绕过前台能力边界。
    convertCapabilityService.validate(sourceFile.getFileExt(), oldTask.getTargetFormat());

    ConvertTask newTask = new ConvertTask();
    newTask.setTaskNo(taskNoGenerator.generate());
    newTask.setUserId(oldTask.getUserId());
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

  private ConvertTaskVO buildVO(ConvertTask task) {
    ConvertTaskVO vo = new ConvertTaskVO();
    BeanUtils.copyProperties(task, vo);

    // 数据库里的任务状态是最终一致状态，Redis 里的状态更接近实时进度，这里优先用 Redis 覆盖展示。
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
}
