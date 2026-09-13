package com.example.douyin_game_ltqd.auth.controller;

import com.example.douyin_game_ltqd.auth.dto.*;
import com.example.douyin_game_ltqd.auth.service.AuthService;
import com.example.douyin_game_ltqd.auth.token.AuthPrincipal;
import com.example.douyin_game_ltqd.common.api.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 登录鉴权接口
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 注册(不自动签发 token) */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.ok();
    }

    /** 登录 */
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }

    /** 刷新访问凭证 */
    @PostMapping("/refresh")
    public ApiResponse<LoginResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.ok(authService.refresh(request.getRefreshToken()));
    }

    /** 登出(access 取请求头,refresh 可选) */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request,
                                    @RequestBody(required = false) LogoutRequest body) {
        authService.logout(bearerToken(request), body == null ? null : body.getRefreshToken());
        return ApiResponse.ok();
    }

    /** 当前登录身份(受保护示例接口) */
    @GetMapping("/me")
    public ApiResponse<AuthPrincipal> me(@AuthenticationPrincipal AuthPrincipal principal) {
        return ApiResponse.ok(principal);
    }

    /** 从 Authorization: Bearer <token> 提取 access token */
    private String bearerToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }
}