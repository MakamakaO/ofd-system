package com.fanny.ofd.service;

import com.fanny.ofd.dto.auth.UpdateUserProfileDTO;
import com.fanny.ofd.entity.SysUser;

public interface UserService {
  SysUser getByUsername(String username);
  SysUser getById(Long id);
  void save(SysUser user);
  SysUser updateProfile(Long userId, UpdateUserProfileDTO dto);
}
