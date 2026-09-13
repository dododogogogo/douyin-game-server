package com.example.douyin_game_ltqd.auth;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 登录鉴权配置(app.auth),由 application.yaml 注入(时长支持 ISO-8601:15m / 7d / 30d)
 */
@Data
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    /** token 模式:jwt | session | hybrid(默认混合) */
    private TokenMode tokenMode = TokenMode.HYBRID;

    /** JWT 子配置 */
    private Jwt jwt = new Jwt();

    /** Redis 会话子配置 */
    private Session session = new Session();

    /** hybrid 子配置 */
    private Hybrid hybrid = new Hybrid();

    /** Redis 键前缀 */
    private RedisKey redisKey = new RedisKey();

    @Data
    public static class Jwt {
        /** 密钥,≥32 字节,生产环境务必通过环境变量 JWT_SECRET 注入 */
        private String secret = "douyin-game-ltqd-default-secret-key-change-me-0123456789";
        /** access token 有效期 */
        private Duration accessTtl = Duration.ofMinutes(15);
        /** 签发者 */
        private String issuer = "douyin-game-ltqd";
    }

    @Data
    public static class Session {
        /** Redis 会话有效期 */
        private Duration ttl = Duration.ofDays(7);
    }

    @Data
    public static class Hybrid {
        /** access token 有效期 */
        private Duration accessTtl = Duration.ofMinutes(15);
        /** refresh token 有效期 */
        private Duration refreshTtl = Duration.ofDays(30);
    }

    @Data
    public static class RedisKey {
        /** 会话 token 键前缀 */
        private String session = "auth:session:";
        /** refresh token 键前缀 */
        private String refresh = "auth:refresh:";
        /** jti 黑名单键前缀(hybrid 登出/踢人) */
        private String blacklist = "auth:blacklist:";
    }

    public enum TokenMode {
        JWT, SESSION, HYBRID
    }
}