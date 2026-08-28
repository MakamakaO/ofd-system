package com.fanny.ofd.service;

import com.fanny.ofd.dto.auth.LoginDTO;
import com.fanny.ofd.dto.auth.RegisterDTO;
import com.fanny.ofd.vo.auth.LoginVO;

public interface AuthService {
  void register(RegisterDTO registerDTO);
  LoginVO login(LoginDTO loginDTO);
}