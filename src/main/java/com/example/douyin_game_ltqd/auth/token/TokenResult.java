package com.example.douyin_game_ltqd.auth.token;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 签发结果:access + refresh 凭证
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResult {

    /** 访问凭证 */
    private String accessToken;

    /** 刷新凭证(纯 jwt 模式下为 null) */
    private String refreshToken;

    /** access 有效期(秒) */
    private long expiresIn;
}