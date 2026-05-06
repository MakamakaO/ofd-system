package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.task.ConvertRecordQueryDTO;
import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertRecordMapper;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.storage.R2StorageService;
import com.fanny.ofd.vo.task.ConvertRecordVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.stream.Collectors;

@Service
public class ConvertRecordServiceImpl implements ConvertRecordService {

  @Resource
  private ConvertRecordMapper convertRecordMapper;

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Resource
  private R2StorageService r2StorageService;

  @Override
  public void save(ConvertRecord record) {
    convertRecordMapper.insert(record);
  }

  @Override
  public IPage<ConvertRecordVO> pageList(ConvertRecordQueryDTO queryDTO, Long userId) {
    Page<ConvertRecord> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<ConvertRecord> wrapper = new LambdaQueryWrapper<ConvertRecord>()
        .eq(ConvertRecord::getUserId, userId)
        .orderByDesc(ConvertRecord::getCreateTime);

    if (queryDTO.getConvertStatus() != null && !queryDTO.getConvertStatus().isBlank()) {
      wrapper.eq(ConvertRecord::getConvertStatus, queryDTO.getConvertStatus());
    }
    if (queryDTO.getSourceFormat() != null && !queryDTO.getSourceFormat().isBlank()) {
      wrapper.eq(ConvertRecord::getSourceFormat, queryDTO.getSourceFormat());
    }
    if (queryDTO.getTargetFormat() != null && !queryDTO.getTargetFormat().isBlank()) {
      wrapper.eq(ConvertRecord::getTargetFormat, queryDTO.getTargetFormat());
    }

    IPage<ConvertRecord> recordPage = convertRecordMapper.selectPage(page, wrapper);

    Page<ConvertRecordVO> voPage = new Page<>();
    voPage.setCurrent(recordPage.getCurrent());
    voPage.setSize(recordPage.getSize());
    voPage.setTotal(recordPage.getTotal());
    voPage.setRecords(
        recordPage.getRecords().stream().map(item -> {
          ConvertRecordVO vo = new ConvertRecordVO();
          BeanUtils.copyProperties(item, vo);

          // 历史记录表本身不直接存 resultFileId，这里运行时补出来，供前端决定是否展示下载按钮。
          ConvertTask task = convertTaskMapper.selectById(item.getTaskId());
          if (task != null) {
            vo.setResultFileId(task.getResultFileId());
          }

          return vo;
        }).collect(Collectors.toList())
    );

    return voPage;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void deleteById(Long id, Long userId) {
    ConvertRecord record = convertRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException("记录不存在");
    }

    if (!record.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权删除该记录");
    }

    ConvertTask task = convertTaskMapper.selectById(record.getTaskId());
    if (task != null && task.getResultFileId() != null) {
      // 历史记录删除时，需要联动删掉对应结果文件，但任务本身仍然保留，便于后续审计和排查。
      deleteResultFileIfExists(task.getResultFileId());

      // MyBatis-Plus 默认更新策略下，updateById 可能忽略 null 字段，
      // 这里显式 set 为 null，确保任务和结果文件的关联被真正清空。
      convertTaskMapper.update(
          null,
          new LambdaUpdateWrapper<ConvertTask>()
              .eq(ConvertTask::getId, task.getId())
              .set(ConvertTask::getResultFileId, null)
      );
    }

    convertRecordMapper.deleteById(id);
  }

  private void deleteResultFileIfExists(Long resultFileId) {
    FileInfo resultFile = fileInfoMapper.selectById(resultFileId);
    if (resultFile == null) {
      return;
    }

    try {
      r2StorageService.deleteFile(resultFile.getObjectKey());
    } catch (Exception e) {
      throw new BusinessException("删除结果文件失败：" + e.getMessage());
    }

    // 只有对象存储删除成功后，才删除数据库记录，避免 file_info 和 R2 状态不一致。
    fileInfoMapper.deleteById(resultFileId);
  }

  @Override
  public void increaseDownloadCountByTaskId(Long taskId) {
    // 一条任务理论上只对应一条当前历史记录，这里取第一条即可。
    ConvertRecord record = convertRecordMapper.selectOne(
        new LambdaQueryWrapper<ConvertRecord>()
            .eq(ConvertRecord::getTaskId, taskId)
            .last("LIMIT 1")
    );
    if (record != null) {
      Integer count = record.getDownloadCount() == null ? 0 : record.getDownloadCount();
      record.setDownloadCount(count + 1);
      convertRecordMapper.updateById(record);
    }
  }
}
