package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 纯 JWT 无状态模式:access 即 JWT,无 refresh,登出为无操作(如需强撤,可扩展 jti 黑名单)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtTokenService implements TokenService {

    private final JwtProvider jwtProvider;
    private final AuthProperties properties;

    @Override
    public TokenResult issue(AuthPrincipal principal) {
        String access = jwtProvider.generate(principal, properties.getJwt().getAccessTtl());
        return TokenResult.builder()
                .accessToken(access)
                .refreshToken(null)
                .expiresIn(properties.getJwt().getAccessTtl().toSeconds())
                .build();
    }

    @Override
    public Optional<AuthPrincipal> parseAccessToken(String accessToken) {
        try {
            JwtPayload payload = jwtProvider.parse(accessToken);
            return Optional.of(new AuthPrincipal(payload.accountId(), payload.username()));
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<TokenResult> refresh(String refreshToken) {
        // 无状态模式不提供刷新
        return Optional.empty();
    }

    @Override
    public void revoke(String accessToken, String refreshToken) {
        // 纯无状态,本地不做撤销;如需强撤可通过黑名单扩展
    }

    @Override
    public AuthProperties.TokenMode mode() {
        return AuthProperties.TokenMode.JWT;
    }
}