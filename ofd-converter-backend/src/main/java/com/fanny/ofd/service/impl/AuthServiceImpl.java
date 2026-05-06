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
      user.setLastLoginTime(LocalDateTime.now());
    }

    return new LoginVO(token, "Bearer", expiresAt);
  }
}
