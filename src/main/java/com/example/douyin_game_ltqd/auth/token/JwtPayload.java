package com.example.douyin_game_ltqd.auth.token;

/**
 * JWT 载荷
 *
 * @param accountId 账号ID
 * @param username  账号名
 * @param jti       令牌唯一ID(用于 hybrid 模式黑名单)
 */
public record JwtPayload(Long accountId, String username, String jti) {
}