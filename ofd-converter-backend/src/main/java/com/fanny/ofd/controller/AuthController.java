package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.auth.LoginDTO;
import com.fanny.ofd.dto.auth.RegisterDTO;
import com.fanny.ofd.service.AuthService;
import com.fanny.ofd.vo.auth.LoginVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证相关接口。
 *
 * <p>负责账号注册与登录，不直接处理权限校验和 token 解析，
 * 这些职责分别由 Service 层和 Spring Security 链路承担。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

  @Resource
  private AuthService authService;

  /**
   * 注册新账号。
   *
   * @param registerDTO 注册表单，包含用户名、密码和基础资料
   * @return 统一成功结果；注册成功后前端通常跳回登录页
   */
  @PostMapping("/register")
  public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
    authService.register(registerDTO);
    return Result.success();
  }

  /**
   * 账号登录。
   *
   * @param loginDTO 登录表单，包含用户名和密码
   * @return 登录结果，包含 JWT、过期时间以及前端建立会话所需的基础信息
   */
  @PostMapping("/login")
  public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
    return Result.success(authService.login(loginDTO));
  }
}
