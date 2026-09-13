package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * 混合模式(JWT + Redis,业界最常用):
 * - access 短期 JWT(无状态,性能好)
 * - refresh token 存 Redis(可续期、可撤销)
 * - 登出/踢人:将 access 的 jti 丢 Redis 黑名单至其过期,并删除 refresh key
 */
@Service
@RequiredArgsConstructor
public class HybridTokenService implements TokenService {

    private static final String SEP = "|";

    private final JwtProvider jwtProvider;
    private final StringRedisTemplate redis;
    private final AuthProperties properties;

    @Override
    public TokenResult issue(AuthPrincipal principal) {
        String access = jwtProvider.generate(principal, properties.getHybrid().getAccessTtl());
        String refresh = genOpaque();
        redis.opsForValue().set(refreshKey(refresh), principal.accountId() + SEP + principal.username(),
                properties.getHybrid().getRefreshTtl());
        return TokenResult.builder()
                .accessToken(access)
                .refreshToken(refresh)
                .expiresIn(properties.getHybrid().getAccessTtl().toSeconds())
                .build();
    }

    @Override
    public Optional<AuthPrincipal> parseAccessToken(String accessToken) {
        final JwtPayload payload;
        try {
            payload = jwtProvider.parse(accessToken);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
        // 已登出/被踢:jti 在黑名单中
        if (Boolean.TRUE.equals(redis.hasKey(blackKey(payload.jti())))) {
            return Optional.empty();
        }
        return Optional.of(new AuthPrincipal(payload.accountId(), payload.username()));
    }

    @Override
    public Optional<TokenResult> refresh(String refreshToken) {
        String key = refreshKey(refreshToken);
        String value = redis.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        String[] parts = value.split("\\" + SEP, 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        AuthPrincipal principal = new AuthPrincipal(Long.valueOf(parts[0]), parts[1]);
        // 旋转 refresh token,防止旧凭证重放
        redis.delete(key);
        String newAccess = jwtProvider.generate(principal, properties.getHybrid().getAccessTtl());
        String newRefresh = genOpaque();
        redis.opsForValue().set(refreshKey(newRefresh), value, properties.getHybrid().getRefreshTtl());
        return Optional.of(TokenResult.builder()
                .accessToken(newAccess)
                .refreshToken(newRefresh)
                .expiresIn(properties.getHybrid().getAccessTtl().toSeconds())
                .build());
    }

    @Override
    public void revoke(String accessToken, String refreshToken) {
        // access:jti 入黑名单(有效期取 access 生命周期,覆盖 token 剩余时长)
        if (accessToken != null && !accessToken.isBlank()) {
            try {
                JwtPayload payload = jwtProvider.parse(accessToken);
                redis.opsForValue().set(blackKey(payload.jti()), "1", properties.getHybrid().getAccessTtl());
            } catch (JwtException | IllegalArgumentException ignored) {
                // 无效 access 无需黑名单
            }
        }
        // refresh:直接删除
        if (refreshToken != null && !refreshToken.isBlank()) {
            redis.delete(refreshKey(refreshToken));
        }
    }

    @Override
    public AuthProperties.TokenMode mode() {
        return AuthProperties.TokenMode.HYBRID;
    }

    private String genOpaque() {
        return UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString();
    }

    private String refreshKey(String token) {
        return properties.getRedisKey().getRefresh() + token;
    }

    private String blackKey(String jti) {
        return properties.getRedisKey().getBlacklist() + jti;
    }
}