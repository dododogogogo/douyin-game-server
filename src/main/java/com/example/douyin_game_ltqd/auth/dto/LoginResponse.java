package com.example.douyin_game_ltqd.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应(token 结果)
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /** 访问凭证 */
    private String accessToken;

    /** 刷新凭证(纯 jwt 模式下为 null) */
    private String refreshToken;

    /** 凭证类型 */
    private String tokenType;

    /** access 有效期(秒) */
    private long expiresIn;

    /** 账号ID */
    private Long accountId;

    /** 账号 */
    private String username;
}