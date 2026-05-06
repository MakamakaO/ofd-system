package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.auth.UpdateUserProfileDTO;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.security.CustomUserDetails;
import com.fanny.ofd.service.UserService;
import com.fanny.ofd.vo.auth.UserInfoVO;
import jakarta.annotation.Resource;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

  @Resource
  private UserService userService;

  @GetMapping("/info")
  public Result<UserInfoVO> info(@AuthenticationPrincipal CustomUserDetails userDetails) {
    SysUser user = userService.getById(userDetails.getUserId());
    return Result.success(toUserInfo(user));
  }

  @PutMapping("/profile")
  public Result<UserInfoVO> updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                          @RequestBody UpdateUserProfileDTO dto) {
    SysUser user = userService.updateProfile(userDetails.getUserId(), dto);
    return Result.success(toUserInfo(user));
  }

  private UserInfoVO toUserInfo(SysUser user) {
    UserInfoVO vo = new UserInfoVO();
    vo.setId(user.getId());
    vo.setUsername(user.getUsername());
    vo.setNickname(user.getNickname());
    vo.setEmail(user.getEmail());
    vo.setPhone(user.getPhone());
    vo.setRole(user.getRole());
    return vo;
  }
}
