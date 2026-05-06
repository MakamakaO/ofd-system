package com.fanny.ofd.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fanny.ofd.common.constant.RoleConstant;
import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.entity.SysUser;
import com.fanny.ofd.mapper.SysUserMapper;
import com.fanny.ofd.service.AdminUserService;
import com.fanny.ofd.vo.admin.AdminUserVO;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class AdminUserServiceImpl implements AdminUserService {

  @Resource
  private SysUserMapper sysUserMapper;

  @Override
  public IPage<AdminUserVO> pageList(AdminUserQueryDTO queryDTO) {
    Page<SysUser> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());

    LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
        .orderByDesc(SysUser::getCreateTime);

    if (queryDTO.getKeyword() != null && !queryDTO.getKeyword().isBlank()) {
      // 关键词同时匹配用户名和昵称，方便后台快速查人。
      wrapper.and(item -> item
          .like(SysUser::getUsername, queryDTO.getKeyword())
          .or()
          .like(SysUser::getNickname, queryDTO.getKeyword())
      );
    }

    if (queryDTO.getStatus() != null) {
      wrapper.eq(SysUser::getStatus, queryDTO.getStatus());
    }

    IPage<SysUser> userPage = sysUserMapper.selectPage(page, wrapper);

    Page<AdminUserVO> voPage = new Page<>();
    voPage.setCurrent(userPage.getCurrent());
    voPage.setSize(userPage.getSize());
    voPage.setTotal(userPage.getTotal());
    voPage.setRecords(
        userPage.getRecords().stream().map(item -> {
          AdminUserVO vo = new AdminUserVO();
          BeanUtils.copyProperties(item, vo);
          return vo;
        }).collect(Collectors.toList())
    );

    return voPage;
  }

  @Override
  public void enable(Long userId) {
    updateStatus(userId, 1);
  }

  @Override
  public void disable(Long userId) {
    SysUser user = sysUserMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    if (RoleConstant.ADMIN.equals(user.getRole())) {
      // 当前系统不允许后台把管理员自己禁用掉，避免把整个后台锁死。
      throw new BusinessException("管理员账号不能禁用");
    }

    updateStatus(userId, 0);
  }

  private void updateStatus(Long userId, Integer status) {
    SysUser user = sysUserMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    // 用户状态只做启用/禁用切换，不删除账号本身。
    user.setStatus(status);
    sysUserMapper.updateById(user);
  }
}
