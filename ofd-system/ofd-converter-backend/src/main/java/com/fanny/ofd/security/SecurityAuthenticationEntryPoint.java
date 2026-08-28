package com.fanny.ofd.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fanny.ofd.common.result.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityAuthenticationEntryPoint implements AuthenticationEntryPoint {

  @Override
  public void commence(HttpServletRequest request,
      HttpServletResponse response,
      AuthenticationException authException) throws IOException, ServletException {
    response.setContentType("application/json;charset=UTF-8");
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

    Result<?> result = Result.fail(401, "未登录或Token已失效");
    response.getWriter().write(new ObjectMapper().writeValueAsString(result));
  }
}