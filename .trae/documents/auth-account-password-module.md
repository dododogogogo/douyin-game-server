# 登录功能 —— 独立 auth 模块(账号密码登录)

## Context(背景)

当前项目是 Spring Boot 4.1.0 + Java 17 的抖音游戏联动签到后端,已具备 player/activity/checkin_record/reward_config 四张表及 JPA/Flyway/Redis 底座,但没有任何业务 Controller/Service,也没有登录入口。

用户希望:先做一个**普通服务器**,把**登录模块化出来**,第一阶段**只做账号密码登录**,并尽可能**解耦、结构清晰**。已确认的选型:

- **Token 机制**:支持 `jwt` / `session`(Redis 会话) / `hybrid`(JWT+Redis 混合,业界最常用)三种模式,通过配置开关切换;hybrid 模式下用短期 Access Token(JWT)+ Refresh Token 存 Redis,登出/踢人把 JWT 的 `jti` 丢 Redis 黑名单。
- **安全处理**:使用 Spring Security(BCrypt + 无状态过滤器链)。
- **账号存储**:独立 `account` 表,与抖音身份解耦(账号密码登录与后续抖音 OAuth 各自独立,均可向下关联 player)。

## 目标架构(模块化)

新增两个独立模块 + 通用底座,与现有业务隔离:

```
com.example.douyin_game_ltqd
├── common/                 # 通用底座(可被所有模块复用)
│   ├── api/ApiResponse.java      统一响应包装 Result
│   ├── api/ErrorCode.java        错误码枚举
│   ├── api/BusinessException.java 业务异常
│   └── handler/GlobalExceptionHandler.java 全局异常兜底
├── auth/                   # 登录鉴权模块(自包含、单点修改)
│   ├── AuthProperties.java         @ConfigurationProperties(app.auth) 配置开关
│   ├── entity/Account.java         账号实体
│   ├── repository/AccountRepository.java
│   ├── dto/LoginRequest, RegisterRequest, LoginResponse(AccessTokenResponse)
│   ├── service/AuthService.java    register / login / refresh / logout
│   ├── controller/AuthController.java  POST /auth/register|login|refresh|logout
│   ├── token/                      三种 token 策略 + 分发 + 解析
│   │   ├── AuthPrincipal.java      登录主体(accountId, username)
│   │   ├── JwtProvider.java        jjwt 生成/解析(供 jwt、hybrid 复用)
│   │   ├── TokenService.java       TokenService 接口
│   │   ├── JwtTokenService.java    纯 JWT 无状态
│   │   ├── SessionTokenService.java  Redis 会话 token
│   │   ├── HybridTokenService.java  JWT access + Redis refresh + jti 黑名单
│   │   └── TokenManager.java        按配置模式分发对应 TokenService
│   ├── filter/TokenAuthenticationFilter.java 无状态鉴权过滤器
│   └── config/SecurityConfig.java  SecurityFilterChain + BCryptPasswordEncoder
```

现有 `entity/`、`repository/` 的 player/activity 等保持不动,避免无谓重构。

## 依赖改动(pom.xml)

新增:
- `spring-boot-starter-security`
- `spring-boot-starter-validation`(DTO 参数校验)
- `io.jsonwebtoken:jjwt-api / jjwt-impl / jjwt-jackson`(0.12.x,JWT 生成与解析)

## 数据库迁移(V2__account.sql)

新增 `account` 表(与抖音 open_id 解耦,独立承载账号密码登录):

```sql
CREATE TABLE account (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username      VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    player_id     BIGINT DEFAULT NULL COMMENT '关联玩家ID(预留,后续游戏数据)',
    status        TINYINT NOT NULL DEFAULT 1 COMMENT '状态:1启用 0禁用',
    created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_account_username (username)
) ENGINE=InnoDB COMMENT='登录账号';
```

`player_id` 暂不加外键,保持账号与玩家两个身份域解耦(第一阶段只做账号密码登录,不联动建玩家)。

## 配置开关(application.yaml 追加)

```yaml
app:
  auth:
    token-mode: hybrid        # jwt | session | hybrid(可切换)
    jwt:
      secret: ${JWT_SECRET:}  # ≥32 字节,Base64/明文可选,生产必配
      access-ttl: 15m
      issuer: douyin-game-ltqd
    session:
      ttl: 7d                  # Redis 会话有效期
    hybrid:
      access-ttl: 15m
      refresh-ttl: 30d
    redis-key:
      session: auth:session:    # 会话 token 键前缀
      refresh: auth:refresh:    # refresh token 键前缀
      blacklist: auth:blacklist: # hybrid 登出/踢人 jti 黑名单前缀
```

## 三种 Token 模式行为

| 模式 | Access | Refresh | 登出/踢人 |
|---|---|---|---|
| jwt | 纯 JWT(无状态) | 无 refresh | 无(纯无状态);可选 jti 黑名单 |
| session | 随机 token 存 Redis | 同一 session 续期(TTL) | Redis 删除 key(即踢下线) |
| hybrid | 短期 JWT(access-ttl) | refresh token 存 Redis | access 的 jti 入黑名单至过期 + 删 refresh key |

职责约定:
- `JwtTokenService` / `HybridTokenService` 共用 `JwtProvider`(jjwt)生成、解析、校验 access。
- `SessionTokenService` / `HybridTokenService` 使用 `StringRedisTemplate`(Redis 依赖已具备,repositories 已禁用扫描,无冲突)。
- `TokenManager` 读取 `app.auth.token-mode`,返回对应 `TokenService`;鉴权过滤器与 AuthService 统一经由它调用,切换模式只改配置、不改代码。

## 核心流程

1. **注册** `POST /auth/register`:校验入参 → username 唯一性检查 → BCrypt 加密 → 写 account → 返回成功(不自动发 token)。
2. **登录** `POST /auth/login`:按 username 查 account → BCrypt 校验 password → 检查 status → TokenManager 按模式签发 token → 返回 LoginResponse。
3. **鉴权** `TokenAuthenticationFilter`:读 `Authorization: Bearer <token>` → 调用当前 TokenService 解析认证 → 无有效 token 时放行让 Security 决定(受保护接口 401)。SecurityFilterChain 开放 `/auth/**`,其余接口要求认证(当前除 auth 外暂无明显业务接口,保持遇真即配)。
4. **刷新** `POST /auth/refresh`:用 refresh token 换取新 access(hybrid 模式)。
5. **登出** `POST /auth/logout`:按模式撤销(黑名单 jti / 删 Redis key)。

## 需要修改/新增文件清单

- 修改:`pom.xml`、`src/main/resources/application.yaml`
- 新增迁移:`src/main/resources/db/migration/V2__account.sql`
- 新增代码:`common/`(ApiResponse/ErrorCode/BusinessException/GlobalExceptionHandler)、`auth/`(entity/repository/dto/service/controller/token 三实现+JwtProvider+TokenManager+AuthPrincipal/filter/config)

## 验证方式

1. `.\mvnw.cmd spring-boot:run`(或 IDE 启动),确认 Flyway 执行 V2 建表、Spring Security 生效。
2. 用 curl / IDEA HTTP 脚本验证:
   - `POST /auth/register` `{username, password}` → 201 成功。
   - `POST /auth/login` → 返回 accessToken(+refreshToken,视模式)。
   - 错误密码 → 401;账号不存在 → 401/404(按 ErrorCode)。
   - `GET` 一个受保护接口带 `Authorization: Bearer <accessToken>` → 200;不带 → 401。
   - `POST /auth/logout` 后再用同一 access → 401;`POST /auth/refresh` 用 refresh 换新 access。
3. 切换 `app.auth.token-mode` 为 `jwt` / `session` 各跑一遍,确认开关切换生效且行为符合上表。
4. `.\mvnw.cmd test` 跑现有测试确保未回归。