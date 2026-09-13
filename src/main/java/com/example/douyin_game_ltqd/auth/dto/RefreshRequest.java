package com.example.douyin_game_ltqd.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 刷新凭证请求
 */
@Data
public class RefreshRequest {

    @NotBlank(message = "刷新凭证不能为空")
    private String refreshToken;
}