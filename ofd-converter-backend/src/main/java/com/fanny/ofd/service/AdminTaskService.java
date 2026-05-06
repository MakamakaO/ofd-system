package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.vo.task.ConvertTaskVO;

public interface AdminTaskService {

  IPage<ConvertTaskVO> pageList(AdminTaskQueryDTO queryDTO);

  ConvertTaskVO getDetail(Long taskId);

  Long retry(Long taskId);
}
