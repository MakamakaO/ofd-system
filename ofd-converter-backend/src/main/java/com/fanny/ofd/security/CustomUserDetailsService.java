package com.fanny.ofd.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.mapper.SysUserMapper;
import jakarta.annotation.Resource;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  @Resource
  private SysUserMapper sysUserMapper;

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    SysUser sysUser = sysUserMapper.selectOne(
        new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username)
            .eq(SysUser::getIsDeleted, 0)
    );

    if (sysUser == null) {
      throw new UsernameNotFoundException("用户不存在");
    }

    return new CustomUserDetails(sysUser);
  }
}