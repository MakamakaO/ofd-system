package com.fanny.ofd.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fanny.ofd.common.result.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {

  @Override
  public void handle(HttpServletRequest request,
      HttpServletResponse response,
      AccessDeniedException accessDeniedException) throws IOException, ServletException {
    response.setContentType("application/json;charset=UTF-8");
    response.setStatus(HttpServletResponse.SC_FORBIDDEN);

    Result<?> result = Result.fail(403, "无权限访问");
    response.getWriter().write(new ObjectMapper().writeValueAsString(result));
  }
}