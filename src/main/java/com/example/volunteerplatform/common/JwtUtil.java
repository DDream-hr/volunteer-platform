package com.example.volunteerplatform.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {

    // 至少 32 个字符，HS256 要求
    private static final String SECRET = "volunteer-platform-secret-key-2026-abc";
    private static final long EXPIRE_MS = 7L * 24 * 60 * 60 * 1000;   // 7 天

    private final SecretKey key =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    /** 签发 */
    public String generate(Long volunteerId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(volunteerId))
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRE_MS))
                .signWith(key)
                .compact();
    }

    /** 解析，失败会抛 JwtException */
    public Long parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return Long.valueOf(claims.getSubject());
    }
}