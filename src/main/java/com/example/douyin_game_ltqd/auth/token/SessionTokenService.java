package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

/**
 * Redis 会话模式:随机不透明 token 存 Redis,可精确控制有效期与即时踢下线
 */
@Service
@RequiredArgsConstructor
public class SessionTokenService implements TokenService {

    private static final String SEP = "|";

    private final StringRedisTemplate redis;
    private final AuthProperties properties;

    @Override
    public TokenResult issue(AuthPrincipal principal) {
        String token = UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString();
        String key = properties.getRedisKey().getSession() + token;
        redis.opsForValue().set(key, principal.accountId() + SEP + principal.username(),
                properties.getSession().getTtl());
        return TokenResult.builder()
                .accessToken(token)
                .refreshToken(token) // 会话模式刷新凭证即同一会话 token
                .expiresIn(properties.getSession().getTtl().toSeconds())
                .build();
    }

    @Override
    public Optional<AuthPrincipal> parseAccessToken(String accessToken) {
        String key = properties.getRedisKey().getSession() + accessToken;
        String value = redis.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        String[] parts = value.split("\\" + SEP, 2);
        if (parts.length != 2) {
            return Optional.empty();
        }
        return Optional.of(new AuthPrincipal(Long.valueOf(parts[0]), parts[1]));
    }

    @Override
    public Optional<TokenResult> refresh(String refreshToken) {
        // 续期:重新设置 TTL 并返回同一会话 token
        String key = properties.getRedisKey().getSession() + refreshToken;
        String value = redis.opsForValue().get(key);
        if (value == null) {
            return Optional.empty();
        }
        Duration ttl = properties.getSession().getTtl();
        redis.opsForValue().set(key, value, ttl);
        return Optional.of(TokenResult.builder()
                .accessToken(refreshToken)
                .refreshToken(refreshToken)
                .expiresIn(ttl.toSeconds())
                .build());
    }

    @Override
    public void revoke(String accessToken, String refreshToken) {
        String key = properties.getRedisKey().getSession() + accessToken;
        redis.delete(key);
    }

    @Override
    public AuthProperties.TokenMode mode() {
        return AuthProperties.TokenMode.SESSION;
    }
}