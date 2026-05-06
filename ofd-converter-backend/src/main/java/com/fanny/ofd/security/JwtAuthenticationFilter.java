package com.fanny.ofd.security;

import jakarta.annotation.Resource;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

  @Resource
  private JwtTokenProvider jwtTokenProvider;

  @Resource
  private CustomUserDetailsService customUserDetailsService;

  @Override
  protected void doFilterInternal(HttpServletRequest request,
      HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    String bearerToken = request.getHeader("Authorization");
    String token = null;

    // 统一只识别标准 Bearer Token，避免把其他自定义头误当成登录凭证。
    if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
      token = bearerToken.substring(7);
    }

    if (token != null && jwtTokenProvider.validateToken(token)
        && SecurityContextHolder.getContext().getAuthentication() == null) {

      // 解析出用户名后，仍然回到 UserDetailsService 重新加载一次用户信息，确保权限来源统一。
      String username = jwtTokenProvider.getUsernameFromToken(token);
      UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

      UsernamePasswordAuthenticationToken authenticationToken =
          new UsernamePasswordAuthenticationToken(
              userDetails,
              null,
              userDetails.getAuthorities()
          );

      authenticationToken.setDetails(
          new WebAuthenticationDetailsSource().buildDetails(request)
      );

      // 成功写入 SecurityContext 后，后续 Controller / Service 就可以直接拿当前登录用户。
      SecurityContextHolder.getContext().setAuthentication(authenticationToken);
    }

    filterChain.doFilter(request, response);
  }
}
