-- =====================================================
-- V2: 登录鉴权 —— account 账号表(账号密码登录)
-- 说明: 与抖音身份解耦,独立承载账号密码登录;player 预留后续联动
-- =====================================================

CREATE TABLE account (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    username      VARCHAR(64)  NOT NULL COMMENT '登录账号',
    password_hash VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码哈希',
    player_id     BIGINT       DEFAULT NULL COMMENT '关联玩家ID(预留,后续游戏数据)',
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1启用 0禁用',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_account_username (username)
) ENGINE = InnoDB COMMENT ='登录账号';