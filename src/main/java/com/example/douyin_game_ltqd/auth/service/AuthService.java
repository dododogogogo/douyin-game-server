package com.example.douyin_game_ltqd.auth.service;

import com.example.douyin_game_ltqd.auth.dto.LoginRequest;
import com.example.douyin_game_ltqd.auth.dto.LoginResponse;
import com.example.douyin_game_ltqd.auth.dto.RegisterRequest;
import com.example.douyin_game_ltqd.auth.entity.Account;
import com.example.douyin_game_ltqd.auth.repository.AccountRepository;
import com.example.douyin_game_ltqd.auth.token.AuthPrincipal;
import com.example.douyin_game_ltqd.auth.token.TokenManager;
import com.example.douyin_game_ltqd.auth.token.TokenResult;
import com.example.douyin_game_ltqd.auth.token.TokenService;
import com.example.douyin_game_ltqd.common.api.BusinessException;
import com.example.douyin_game_ltqd.common.api.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录业务:注册 / 登录 / 刷新 / 登出(委托 TokenManager 按模式签发)
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final byte STATUS_ENABLED = 1;

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenManager tokenManager;

    @Transactional
    public void register(RegisterRequest request) {
        if (accountRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
        }
        Account account = new Account();
        account.setUsername(request.getUsername());
        account.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        account.setStatus(STATUS_ENABLED);
        accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Account account = accountRepository.findByUsername(request.getUsername())
                // 统一为"账号或密码错误",避免账号枚举
                .orElseThrow(() -> new BusinessException(ErrorCode.BAD_CREDENTIALS));

        if (!passwordEncoder.matches(request.getPassword(), account.getPasswordHash())) {
            throw new BusinessException(ErrorCode.BAD_CREDENTIALS);
        }
        if (account.getStatus() == null || account.getStatus() != STATUS_ENABLED) {
            throw new BusinessException(ErrorCode.ACCOUNT_DISABLED);
        }
        return toLoginResponse(account, tokenManager.active().issue(new AuthPrincipal(account.getId(), account.getUsername())));
    }

    @Transactional
    public LoginResponse refresh(String refreshToken) {
        TokenResult result = tokenManager.active().refresh(refreshToken)
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));
        // refresh 返回的 payload 不含账号信息,这里从 token 解析 access 获取账号
        AuthPrincipal principal = tokenManager.active().parseAccessToken(result.getAccessToken())
                .orElseThrow(() -> new BusinessException(ErrorCode.REFRESH_TOKEN_INVALID));
        return LoginResponse.builder()
                .accessToken(result.getAccessToken())
                .refreshToken(result.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(result.getExpiresIn())
                .accountId(principal.accountId())
                .username(principal.username())
                .build();
    }

    @Transactional
    public void logout(String accessToken, String refreshToken) {
        tokenManager.active().revoke(accessToken, refreshToken);
    }

    private LoginResponse toLoginResponse(Account account, TokenResult result) {
        return LoginResponse.builder()
                .accessToken(result.getAccessToken())
                .refreshToken(result.getRefreshToken())
                .tokenType("Bearer")
                .expiresIn(result.getExpiresIn())
                .accountId(account.getId())
                .username(account.getUsername())
                .build();
    }
}