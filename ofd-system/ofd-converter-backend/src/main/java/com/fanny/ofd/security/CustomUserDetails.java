package com.fanny.ofd.security;

import com.fanny.ofd.entity.SysUser;
import lombok.Getter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

  private final SysUser sysUser;

  public CustomUserDetails(SysUser sysUser) {
    this.sysUser = sysUser;
  }

  @Override
  public Collection<SimpleGrantedAuthority> getAuthorities() {
    return List.of(new SimpleGrantedAuthority("ROLE_" + sysUser.getRole()));
  }

  @Override
  public String getPassword() {
    return sysUser.getPassword();
  }

  @Override
  public String getUsername() {
    return sysUser.getUsername();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return sysUser.getStatus() != null && sysUser.getStatus() == 1;
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return sysUser.getStatus() != null && sysUser.getStatus() == 1;
  }

  public Long getUserId() {
    return sysUser.getId();
  }

  public String getRole() {
    return sysUser.getRole();
  }
}