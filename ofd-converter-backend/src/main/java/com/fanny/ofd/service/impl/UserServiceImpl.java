package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.auth.UpdateUserProfileDTO;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.mapper.SysUserMapper;
import com.fanny.ofd.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

  @Resource
  private SysUserMapper sysUserMapper;

  @Override
  public SysUser getByUsername(String username) {
    return sysUserMapper.selectOne(
        new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username)
            .eq(SysUser::getIsDeleted, 0)
    );
  }

  @Override
  public SysUser getById(Long id) {
    return sysUserMapper.selectById(id);
  }

  @Override
  public void save(SysUser user) {
    sysUserMapper.insert(user);
  }

  @Override
  public SysUser updateProfile(Long userId, UpdateUserProfileDTO dto) {
    SysUser user = sysUserMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    // 当前只开放昵称、邮箱、手机号自助修改，用户名和角色仍由后台或注册流程控制。
    user.setNickname(dto.getNickname());
    user.setEmail(dto.getEmail());
    user.setPhone(dto.getPhone());
    sysUserMapper.updateById(user);
    return sysUserMapper.selectById(userId);
  }
}
