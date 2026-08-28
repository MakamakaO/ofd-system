package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.constant.RoleConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.auth.*;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.security.JwtTokenProvider;
import com.fanny.ofd.service.AuthService;
import com.fanny.ofd.service.UserService;
import com.fanny.ofd.vo.auth.LoginVO;
import jakarta.annotation.Resource;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

  @Resource
  private UserService userService;

  @Resource
  private PasswordEncoder passwordEncoder;

  @Resource
  private AuthenticationManager authenticationManager;

  @Resource
  private JwtTokenProvider jwtTokenProvider;

  @Override
  public void register(RegisterDTO registerDTO) {
    SysUser existUser = userService.getByUsername(registerDTO.getUsername());
    if (existUser != null) {
      throw new BusinessException("用户名已存在");
    }

    SysUser user = new SysUser();
    user.setUsername(registerDTO.getUsername());
    // 密码只保存加密结果，后续登录统一交给 Spring Security 的 PasswordEncoder 校验。
    user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
    user.setNickname(registerDTO.getNickname());
    user.setEmail(registerDTO.getEmail());
    user.setPhone(registerDTO.getPhone());
    user.setRole(RoleConstant.USER);
    user.setStatus(1);
    user.setLastLoginTime(null);

    userService.save(user);
  }

  @Override
  public LoginVO login(LoginDTO loginDTO) {
    // 登录认证完全交给 AuthenticationManager，避免在业务层重复拼密码校验逻辑。
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            loginDTO.getUsername(),
            loginDTO.getPassword()
        )
    );

    String token = jwtTokenProvider.generateToken(authentication);
    long expiresAt = System.currentTimeMillis() + jwtTokenProvider.getExpiration();

    SysUser user = userService.getByUsername(loginDTO.getUsername());
    if (user != null) {
      // 最后登录时间只作为审计信息使用，不影响 token 的生成与校验。
      user.setLastLoginTime(LocalDateTime.now());
    }

    // 前端拿到 expiresAt 后会同时做 JWT 绝对过期和空闲超时控制。
    return new LoginVO(token, "Bearer", expiresAt);
  }
}
