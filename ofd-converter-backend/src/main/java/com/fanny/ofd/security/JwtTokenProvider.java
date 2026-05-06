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
    byte[] keyBytes = Decoders.BASE64.decode(
        java.util.Base64.getEncoder().encodeToString(secret.getBytes())
    );
    this.secretKey = Keys.hmacShaKeyFor(keyBytes);
  }

  public String generateToken(Authentication authentication) {
    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
    Date now = new Date();
    Date expireDate = new Date(now.getTime() + expiration);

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
      return false;
    }
  }
}
