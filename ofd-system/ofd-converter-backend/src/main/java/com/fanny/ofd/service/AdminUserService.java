package com.fanny.ofd.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.vo.admin.AdminUserVO;

public interface AdminUserService {

  IPage<AdminUserVO> pageList(AdminUserQueryDTO queryDTO);

  void enable(Long userId);

  void disable(Long userId);
}
