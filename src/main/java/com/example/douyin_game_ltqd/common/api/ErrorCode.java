package com.example.douyin_game_ltqd.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务错误码
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(0, "成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证或认证已失效"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),

    // 登录鉴权
    USERNAME_ALREADY_EXISTS(1001, "账号已存在"),
    ACCOUNT_NOT_FOUND(1002, "账号不存在"),
    BAD_CREDENTIALS(1003, "账号或密码错误"),
    ACCOUNT_DISABLED(1004, "账号已被禁用"),
    INVALID_TOKEN(1005, "无效的访问凭证"),
    TOKEN_EXPIRED(1006, "访问凭证已过期"),
    REFRESH_TOKEN_INVALID(1007, "无效的刷新凭证"),
    TOKEN_REVOKED(1008, "访问凭证已注销"),

    // 系统
    INTERNAL_ERROR(500, "系统内部错误");

    private final int code;
    private final String message;
}