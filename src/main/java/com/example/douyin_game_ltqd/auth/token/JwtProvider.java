package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 生成与解析(jjwt),供 jwt / hybrid 模式复用
 */
@Component
public class JwtProvider {

    /** 载荷中账号名的 claim 名(账号ID走标准 sub 声明) */
    private static final String CLAIM_USERNAME = "username";

    private final SecretKey key;
    private final String issuer;
    private final Duration accessTtl;

    public JwtProvider(AuthProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.getJwt().getSecret().getBytes(StandardCharsets.UTF_8));
        this.issuer = properties.getJwt().getIssuer();
        this.accessTtl = properties.getJwt().getAccessTtl();
    }

    /** 生成 access JWT(含 jti) */
    public String generate(AuthPrincipal principal, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(principal.accountId()))
                .claim(CLAIM_USERNAME, principal.username())
                .id(UUID.randomUUID().toString())
                .issuer(issuer)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }

    /** 解析并校验 JWT(过期/签名错误/issuer 不符均抛出 JwtException) */
    public JwtPayload parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        // 账号ID写在标准 sub 中,必须与 generate() 保持一致
        String subject = claims.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new JwtException("JWT 缺少 sub 声明");
        }
        return new JwtPayload(
                Long.valueOf(subject),
                claims.get(CLAIM_USERNAME, String.class),
                claims.getId());
    }

    /** access 默认有效期(jwt 模式) */
    public Duration accessTtl() {
        return accessTtl;
    }
}