package com.korit.perfume.security.jwt;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtils {

    private final String jwtSecret = "your-256bit-very-long-secret-key";
    private final long jwtExpirationMs = 1000 * 60 * 60 * 3; // Access Token 3시간
    private final long verifyTokenExpirationMs = 1000 * 60 * 10; // ⭐ Verify Token 10분

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    // Access Token 생성
    public String generateToken(Long userId, String email) {
        return Jwts.builder()
                .setSubject(email)
                .claim("id", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + jwtExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ⭐ Verify Token 생성 메소드 추가
    public String generateVerifyToken(Integer userId) {
        return Jwts.builder()
                .setSubject("VerifyToken")
                .claim("id", userId)
                .setIssuedAt(new Date())
                .setExpiration(new Date(new Date().getTime() + verifyTokenExpirationMs))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Claims 파싱 (Validation과 MailService에서 사용)
    public Claims parseClaims(String token) {
        return Jwts.parser()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public boolean validateToken(String token) {
        try { parseClaims(token); return true; }
        catch (JwtException | IllegalArgumentException e) { return false; }
    }
    public String getEmailFromToken(String token) { return parseClaims(token).getSubject(); }
}