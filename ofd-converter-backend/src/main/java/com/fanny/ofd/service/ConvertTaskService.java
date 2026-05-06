package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.task.ConvertTaskQueryDTO;
import com.fanny.ofd.dto.task.SubmitConvertTaskDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.vo.task.ConvertTaskVO;

public interface ConvertTaskService {

  Long submitTask(SubmitConvertTaskDTO dto, Long userId);

  Long retryTask(Long taskId, Long userId);

  IPage<ConvertTaskVO> pageList(ConvertTaskQueryDTO queryDTO, Long userId);

  ConvertTaskVO getDetail(Long taskId, Long userId);

  ConvertTask getById(Long taskId);

  void updateById(ConvertTask task);
}
