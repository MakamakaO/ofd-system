package com.fanny.ofd.config;

import com.fanny.ofd.security.*;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
/**
 * Spring Security 主配置。
 *
 * <p>系统采用前后端分离模式，因此整体策略是：
 * JWT 鉴权、无状态会话、关闭表单登录和 HTTP Basic。
 */
public class SecurityConfig {

  @Resource
  private JwtAuthenticationFilter jwtAuthenticationFilter;

  @Resource
  private SecurityAuthenticationEntryPoint authenticationEntryPoint;

  @Resource
  private SecurityAccessDeniedHandler accessDeniedHandler;

  /**
   * 密码编码器。
   *
   * @return BCrypt 编码器
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 提供认证管理器，供登录流程主动触发认证。
   *
   * @param configuration Spring Security 认证配置
   * @return 认证管理器
   * @throws Exception 获取认证管理器时的异常
   */
  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
    return configuration.getAuthenticationManager();
  }

  /**
   * 配置主过滤器链。
   *
   * @param http Security DSL
   * @return 安全过滤器链
   * @throws Exception 构建过滤器链时的异常
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(cors -> {})
        .csrf(csrf -> csrf.disable())

        // 当前系统完全走前后端分离 + JWT，不启用表单登录、Basic 认证和服务端 Session。
        .formLogin(form -> form.disable())
        .httpBasic(basic -> basic.disable())
        .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )
        .authorizeHttpRequests(auth -> auth
            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
            .requestMatchers(
                "/auth/login",
                "/auth/register"
            ).permitAll()
            // 管理端统一放在 /admin/** 下，通过角色一次性拦住。
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated()
        )
        .exceptionHandling(ex -> ex
            .authenticationEntryPoint(authenticationEntryPoint)
            .accessDeniedHandler(accessDeniedHandler)
        )
        // JWT 过滤器要早于用户名密码过滤器执行，这样进入 Controller 前就能拿到登录用户上下文。
        .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

    return http.build();
  }
}
