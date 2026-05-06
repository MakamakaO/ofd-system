package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.auth.LoginDTO;
import com.fanny.ofd.dto.auth.RegisterDTO;
import com.fanny.ofd.service.AuthService;
import com.fanny.ofd.vo.auth.LoginVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

  @Resource
  private AuthService authService;

  @PostMapping("/register")
  public Result<Void> register(@Valid @RequestBody RegisterDTO registerDTO) {
    authService.register(registerDTO);
    return Result.success();
  }

  @PostMapping("/login")
  public Result<LoginVO> login(@Valid @RequestBody LoginDTO loginDTO) {
    return Result.success(authService.login(loginDTO));
  }
}