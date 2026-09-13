package com.example.douyin_game_ltqd.auth.token;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Token 策略管理器:根据配置的 token-mode 分发对应实现。
 * 切换模式只改配置(app.auth.token-mode),无需改代码。
 */
@Slf4j
@Component
public class TokenManager {

    private final Map<AuthProperties.TokenMode, TokenService> services = new EnumMap<>(AuthProperties.TokenMode.class);
    private final AuthProperties properties;

    public TokenManager(List<TokenService> tokenServices, AuthProperties properties) {
        this.properties = properties;
        for (TokenService service : tokenServices) {
            services.put(service.mode(), service);
        }
    }

    /** 获取当前配置模式对应的 TokenService,并记录日志便于排查 */
    public TokenService active() {
        TokenService service = services.get(properties.getTokenMode());
        if (service == null) {
            throw new IllegalStateException("Unsupported token-mode: " + properties.getTokenMode());
        }
        return service;
    }

    public AuthProperties.TokenMode mode() {
        return properties.getTokenMode();
    }
}