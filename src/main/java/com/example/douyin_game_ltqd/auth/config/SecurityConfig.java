package com.example.douyin_game_ltqd.auth.config;

import com.example.douyin_game_ltqd.auth.AuthProperties;
import com.example.douyin_game_ltqd.auth.filter.TokenAuthenticationFilter;
import com.example.douyin_game_ltqd.auth.token.TokenManager;
import com.example.douyin_game_ltqd.common.api.ApiResponse;
import com.example.douyin_game_ltqd.common.api.ErrorCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.nio.charset.StandardCharsets;

/**
 * Spring Security 配置:无状态(STATELESS)+ Token 过滤器 + BCrypt。
 * 开放 /auth 下的注册/登录/刷新/登出,其余接口(含 /auth/me)需认证。
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AuthProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   TokenManager tokenManager,
                                                   ObjectMapper objectMapper) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/auth/register",
                                "/auth/login",
                                "/auth/refresh",
                                "/auth/logout",
                                "/error",
                                "/actuator/health").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint((request, response, ex) ->
                                writeJson(response, 401, ErrorCode.UNAUTHORIZED, objectMapper))
                        .accessDeniedHandler((request, response, ex) ->
                                writeJson(response, 403, ErrorCode.FORBIDDEN, objectMapper)))
                .addFilterBefore(new TokenAuthenticationFilter(tokenManager),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void writeJson(jakarta.servlet.http.HttpServletResponse response,
                           int status, ErrorCode code, ObjectMapper objectMapper) throws java.io.IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(response.getWriter(), ApiResponse.error(code));
    }
}