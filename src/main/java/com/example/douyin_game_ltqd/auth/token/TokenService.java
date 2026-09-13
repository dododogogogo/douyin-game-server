package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;

import java.util.Optional;

/**
 * Token 策略接口:签发 / 解析校验 / 刷新 / 撤销。
 * 通过 TokenManager 按配置模式分发对应实现。
 */
public interface TokenService {

    /** 为登录主体签发凭证 */
    TokenResult issue(AuthPrincipal principal);

    /** 解析并校验访问凭证,有效则返回身份,无效返回 empty */
    Optional<AuthPrincipal> parseAccessToken(String accessToken);

    /** 用刷新凭证换取新的访问凭证;不支持刷新时返回 empty */
    Optional<TokenResult> refresh(String refreshToken);

    /** 撤销访问凭证(+刷新凭证,如有);登出/踢人 */
    void revoke(String accessToken, String refreshToken);

    /** 供 TokenManager 识别当前实现对应的模式 */
    AuthProperties.TokenMode mode();
}