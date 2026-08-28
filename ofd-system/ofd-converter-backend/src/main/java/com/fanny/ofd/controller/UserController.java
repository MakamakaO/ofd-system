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

/**
 * 当前登录用户资料接口。
 *
 * <p>只允许用户查看和更新自己的基础资料，不承担管理员用户管理职责。
 */
@RestController
@RequestMapping("/user")
public class UserController {

  @Resource
  private UserService userService;

  /**
   * 获取当前登录用户信息。
   *
   * @param userDetails 当前登录用户
   * @return 用于前端导航、个人中心展示的用户资料
   */
  @GetMapping("/info")
  public Result<UserInfoVO> info(@AuthenticationPrincipal CustomUserDetails userDetails) {
    SysUser user = userService.getById(userDetails.getUserId());
    return Result.success(toUserInfo(user));
  }

  /**
   * 更新当前用户个人资料。
   *
   * @param userDetails 当前登录用户
   * @param dto 允许修改的资料字段，如昵称、邮箱、手机号
   * @return 更新后的用户资料，供前端立即刷新本地状态
   */
  @PutMapping("/profile")
  public Result<UserInfoVO> updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                          @RequestBody UpdateUserProfileDTO dto) {
    SysUser user = userService.updateProfile(userDetails.getUserId(), dto);
    return Result.success(toUserInfo(user));
  }

  /**
   * 将数据库实体转换为前端使用的用户信息视图对象。
   *
   * @param user 用户实体
   * @return 过滤掉敏感字段后的用户信息
   */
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
