package com.example.douyin_game_ltqd.auth.token;

/**
 * 登录主体(认证后携带的身份信息)
 *
 * @param accountId 账号ID
 * @param username  账号名
 */
public record AuthPrincipal(Long accountId, String username) {
}