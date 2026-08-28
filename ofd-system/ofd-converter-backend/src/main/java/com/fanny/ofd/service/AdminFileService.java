package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.vo.file.FileInfoVO;

public interface AdminFileService {

  IPage<FileInfoVO> pageList(AdminFileQueryDTO queryDTO);

  void deleteById(Long fileId);
}
