package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.task.ConvertRecordQueryDTO;
import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.vo.task.ConvertRecordVO;

public interface ConvertRecordService {

  void save(ConvertRecord record);

  IPage<ConvertRecordVO> pageList(ConvertRecordQueryDTO queryDTO, Long userId);

  void deleteById(Long id, Long userId);

  void increaseDownloadCountByTaskId(Long taskId);
}