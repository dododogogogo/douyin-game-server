package com.example.douyin_game_ltqd.auth.filter;

import com.example.douyin_game_ltqd.auth.token.AuthPrincipal;
import com.example.douyin_game_ltqd.auth.token.TokenManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * 无状态鉴权过滤器:解析 Authorization: Bearer <accessToken>,
 * 交由当前激活的 TokenService 校验并写入 SecurityContext。
 * 校验失败(缺失/无效/黑名单)则放行,由 SecurityConfig 决定是否 401。
 */
@RequiredArgsConstructor
public class TokenAuthenticationFilter extends OncePerRequestFilter {

    private final TokenManager tokenManager;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            String accessToken = header.substring(7);
            Optional<AuthPrincipal> principal = tokenManager.active().parseAccessToken(accessToken);
            principal.ifPresent(p -> {
                var authentication = new UsernamePasswordAuthenticationToken(
                        p, null, AuthorityUtils.NO_AUTHORITIES);
                SecurityContextHolder.getContext().setAuthentication(authentication);
            });
        }
        filterChain.doFilter(request, response);
    }
}