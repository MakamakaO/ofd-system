package com.fanny.ofd.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtTokenProvider {

  @Value("${jwt.secret}")
  private String secret;

  @Value("${jwt.expiration}")
  private long expiration;

  private SecretKey secretKey;

  @PostConstruct
  public void init() {
    // JJWT 需要足够长度的密钥字节，这里把配置里的明文 secret 统一转换成可用的 HMAC key。
    byte[] keyBytes = Decoders.BASE64.decode(
        java.util.Base64.getEncoder().encodeToString(secret.getBytes())
    );
    this.secretKey = Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(Authentication authentication) {
    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
    Date now = new Date();
    Date expireDate = new Date(now.getTime() + expiration);

    // token 内除了用户名，还写入 userId 和 role，便于前后端都能快速识别当前身份。
    return Jwts.builder()
        .subject(userDetails.getUsername())
        .claim("userId", userDetails.getUserId())
        .claim("role", userDetails.getRole())
        .issuedAt(now)
        .expiration(expireDate)
        .signWith(secretKey)
        .compact();
  }

  public long getExpiration() {
    return expiration;
  }

  public String getUsernameFromToken(String token) {
    return Jwts.parser()
        .verifyWith(secretKey)
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject();
  }

  public boolean validateToken(String token) {
    try {
      Jwts.parser()
          .verifyWith(secretKey)
          .build()
          .parseSignedClaims(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      // 非法、篡改、过期等情况统一返回 false，由调用方决定清理会话或拒绝访问。
      return false;
    }
  }
}
