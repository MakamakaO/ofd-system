package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.vo.file.FileInfoVO;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

  FileInfoVO upload(MultipartFile file, Long userId);

  IPage<FileInfoVO> pageList(FileQueryDTO queryDTO, Long userId);

  void deleteById(Long fileId, Long userId);

  FileInfo getById(Long fileId);

  FileInfo createResultFile(Long userId,
      String originalName,
      String storedName,
      String objectKey,
      String fileUrl,
      Long fileSize,
      String fileExt,
      String mimeType);

  byte[] downloadFile(Long fileId, Long userId);

  String buildDownloadFileName(FileInfo fileInfo);

  void increaseDownloadCountIfNeeded(FileInfo fileInfo);
}