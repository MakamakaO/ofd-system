package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.constant.FileCategoryConstant;
import com.fanny.ofd.common.constant.TaskStatusConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.config.R2Properties;
import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.storage.R2StorageService;
import com.fanny.ofd.util.FileUtil;
import com.fanny.ofd.vo.file.FileInfoVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.fanny.ofd.service.SysConfigService;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Service
public class FileServiceImpl implements FileService {

  @Resource
  private FileInfoMapper fileInfoMapper;

  @Resource
  private R2StorageService r2StorageService;

  @Resource
  private R2Properties r2Properties;

  @Resource
  private ConvertTaskMapper convertTaskMapper;

  @Resource
  private ConvertRecordService convertRecordService;

  @Resource
  private SysConfigService sysConfigService;

  @Override
  public FileInfoVO upload(MultipartFile file, Long userId) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException("上传文件不能为空");
    }

    // 上传时同时生成一个对用户透明的 storedName，避免直接把原文件名作为对象存储路径。
    String originalName = file.getOriginalFilename();
    String storedName = FileUtil.generateStoredFileName(originalName);
    String fileExt = FileUtil.getExtension(originalName);
    String objectKey = FileUtil.buildObjectKey(userId, FileCategoryConstant.SOURCE, storedName);

    String fileUrl = r2StorageService.uploadFile(file, objectKey);

    // file_info 既保存业务归属信息，也保存对象存储定位信息，后续下载/转换都会依赖这里。
    FileInfo fileInfo = new FileInfo();
    fileInfo.setUserId(userId);
    fileInfo.setOriginalName(originalName);
    fileInfo.setStoredName(storedName);
    fileInfo.setBucketName(r2Properties.getBucketName());
    fileInfo.setObjectKey(objectKey);
    fileInfo.setFileUrl(fileUrl);
    fileInfo.setFileSize(file.getSize());
    fileInfo.setFileExt(fileExt);
    fileInfo.setMimeType(file.getContentType());
    fileInfo.setFileCategory(FileCategoryConstant.SOURCE);
    fileInfo.setStorageProvider("R2");
    fileInfo.setUploadTime(LocalDateTime.now());
    fileInfo.setExpireTime(LocalDateTime.now().plusDays(sysConfigService.getFileExpireDays()));

    fileInfoMapper.insert(fileInfo);

    FileInfoVO vo = new FileInfoVO();
    BeanUtils.copyProperties(fileInfo, vo);
    return vo;
  }

  @Override
  public IPage<FileInfoVO> pageList(FileQueryDTO queryDTO, Long userId) {
    Page<FileInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<FileInfo> wrapper = new LambdaQueryWrapper<FileInfo>()
        .eq(FileInfo::getUserId, userId)
        .orderByDesc(FileInfo::getUploadTime);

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
  public void deleteById(Long fileId, Long userId) {
    FileInfo fileInfo = fileInfoMapper.selectById(fileId);
    if (fileInfo == null) {
      throw new BusinessException("文件不存在");
    }

    if (!fileInfo.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权删除该文件");
    }

    if (FileCategoryConstant.SOURCE.equals(fileInfo.getFileCategory())) {
      // 源文件一旦被执行中的任务引用，就不能删，否则任务链路会在下载源文件时断掉。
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
      // 结果文件如果已经挂到任务记录上，删除会破坏历史可追溯性，这里强制走“删历史联动删结果”的业务入口。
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

  @Override
  public FileInfo getById(Long fileId) {
    return fileInfoMapper.selectById(fileId);
  }

  @Override
  public FileInfo createResultFile(Long userId,
      String originalName,
      String storedName,
      String objectKey,
      String fileUrl,
      Long fileSize,
      String fileExt,
      String mimeType) {

    // 结果文件和源文件共用一张表，只通过 fileCategory 区分用途，方便统一做过期清理。
    FileInfo fileInfo = new FileInfo();
    fileInfo.setUserId(userId);
    fileInfo.setOriginalName(originalName);
    fileInfo.setStoredName(storedName);
    fileInfo.setBucketName(r2Properties.getBucketName());
    fileInfo.setObjectKey(objectKey);
    fileInfo.setFileUrl(fileUrl);
    fileInfo.setFileSize(fileSize);
    fileInfo.setFileExt(fileExt);
    fileInfo.setMimeType(mimeType);
    fileInfo.setFileCategory(FileCategoryConstant.RESULT);
    fileInfo.setStorageProvider("R2");
    fileInfo.setUploadTime(LocalDateTime.now());
    fileInfo.setExpireTime(LocalDateTime.now().plusDays(sysConfigService.getFileExpireDays()));

    fileInfoMapper.insert(fileInfo);
    return fileInfo;
  }

  @Override
  public byte[] downloadFile(Long fileId, Long userId) {
    FileInfo fileInfo = fileInfoMapper.selectById(fileId);
    if (fileInfo == null) {
      throw new BusinessException("文件不存在");
    }

    if (!fileInfo.getUserId().equals(userId)) {
      throw new BusinessException(403, "无权下载该文件");
    }

    // 只有结果文件下载才会计入历史记录下载次数，源文件下载不计入转换统计。
    increaseDownloadCountIfNeeded(fileInfo);

    return r2StorageService.downloadFile(fileInfo.getObjectKey());
  }

  @Override
  public String buildDownloadFileName(FileInfo fileInfo) {
    return fileInfo.getOriginalName() != null && !fileInfo.getOriginalName().isBlank()
        ? fileInfo.getOriginalName()
        : fileInfo.getStoredName();
  }

  @Override
  public void increaseDownloadCountIfNeeded(FileInfo fileInfo) {
    if (!FileCategoryConstant.RESULT.equals(fileInfo.getFileCategory())) {
      return;
    }

    // 下载次数统计挂在 convert_record 上，所以这里需要先通过 resultFileId 反查对应任务。
    ConvertTask task = convertTaskMapper.selectOne(
        new LambdaQueryWrapper<ConvertTask>()
            .eq(ConvertTask::getResultFileId, fileInfo.getId())
            .last("LIMIT 1")
    );

    if (task != null) {
      convertRecordService.increaseDownloadCountByTaskId(task.getId());
    }
  }
}
