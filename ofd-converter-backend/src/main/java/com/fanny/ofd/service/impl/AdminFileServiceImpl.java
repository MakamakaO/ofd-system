package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.constant.FileCategoryConstant;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.service.AdminFileService;
import com.fanny.ofd.storage.R2StorageService;
import com.fanny.ofd.vo.file.FileInfoVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class AdminFileServiceImpl implements AdminFileService {

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private R2StorageService r2StorageService;

  @Override
  public IPage<FileInfoVO> pageList(AdminFileQueryDTO queryDTO) {
    Page<FileInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<FileInfo>()
        .orderByDesc(FileInfo::getUploadTime);

    if (queryDTO.getUserId() != null) {
      wrapper.eq(FileInfo::getUserId, queryDTO.getUserId());
    }

    if (queryDTO.getFileCategory() != null && !queryDTO.getFileCategory().isBlank()) {
      wrapper.eq(FileInfo::getFileCategory, queryDTO.getFileCategory());
    }

    if (queryDTO.getFileExt() != null && !queryDTO.getFileExt().isBlank()) {
      wrapper.eq(FileInfo::getFileExt, queryDTO.getFileExt());
    }

    IPage<FileInfo> filePage = fileInfoMapper.selectPage(page, wrapper);

    Page<FileInfoVO> voPage = new Page<>();
    voPage.setCurrent(filePage.getCurrent());
    voPage.setSize(filePage.getSize());
    voPage.setTotal(filePage.getTotal());
    voPage.setRecords(
        filePage.getRecords().stream().map(item -> {
          FileInfoVO vo = new FileInfoVO();
          BeanUtils.copyProperties(item, vo);
          return vo;
        }).collect(Collectors.toList())
    );

    return voPage;
  }

  @Override
  public void deleteById(Long fileId) {
    FileInfo fileInfo = fileInfoMapper.selectById(fileId);
    if (fileInfo == null) {
      throw new BusinessException("文件不存在");
    }

    if (FileCategoryConstant.SOURCE.equals(fileInfo.getFileCategory())) {
      ConvertTask runningTask = convertTaskMapper.selectOne(
          new LambdaQueryWrapper<ConvertTask>()
              .eq(ConvertTask::getSourceFileId, fileId)
              .in(ConvertTask::getStatus, TaskStatusConstant.WAITING, TaskStatusConstant.PROCESSING)
              .last("LIMIT 1")
      );

      if (runningTask != null) {
        throw new BusinessException("该源文件正在被转换任务使用，暂时不能删除");
      }
    }

    if (FileCategoryConstant.RESULT.equals(fileInfo.getFileCategory())) {
      ConvertTask relatedTask = convertTaskMapper.selectOne(
          new LambdaQueryWrapper<ConvertTask>()
              .eq(ConvertTask::getResultFileId, fileId)
              .last("LIMIT 1")
      );

      if (relatedTask != null) {
        throw new BusinessException("该结果文件已关联转换任务记录，暂不支持直接删除");
      }
    }

    r2StorageService.deleteFile(fileInfo.getObjectKey());
    fileInfoMapper.deleteById(fileId);
  }
}
