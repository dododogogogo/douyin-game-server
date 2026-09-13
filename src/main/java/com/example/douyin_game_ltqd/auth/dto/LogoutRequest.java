package com.example.douyin_game_ltqd.auth.dto;

import lombok.Data;

/**
 * 登出请求(refreshToken 可选;access 从 Authorization 请求头获取)
 */
@Data
public class LogoutRequest {

    private String refreshToken;
}