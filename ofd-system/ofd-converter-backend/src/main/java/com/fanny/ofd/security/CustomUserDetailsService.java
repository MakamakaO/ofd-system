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
    // Spring Security 最终都会通过这里把数据库用户转成 UserDetails。
    SysUser sysUser = sysUserMapper.selectOne(
        new LambdaQueryWrapper<SysUser>()
            .eq(SysUser::getUsername, username)
            .eq(SysUser::getIsDeleted, 0)
    );

    if (sysUser == null) {
      throw new UsernameNotFoundException("用户不存在");
    }

    // 这里统一封装成自定义 UserDetails，后续 JWT 和权限判断都复用同一份用户结构。
    return new CustomUserDetails(sysUser);
  }
}
