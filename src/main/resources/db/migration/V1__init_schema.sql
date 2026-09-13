-- =====================================================
-- V1: 抖音游戏联动签到 初始表结构
-- 说明: 核心四表 player / activity / checkin_record / reward_config
-- =====================================================

-- 玩家表
CREATE TABLE player (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    open_id     VARCHAR(64)  NOT NULL COMMENT '抖音平台唯一标识',
    nickname    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    avatar_url  VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1启用 0禁用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_player_open_id (open_id)
) ENGINE = InnoDB COMMENT ='玩家';

-- 签到活动表
CREATE TABLE activity (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    name        VARCHAR(100) NOT NULL COMMENT '活动名称',
    start_time  DATETIME     NOT NULL COMMENT '开始时间',
    end_time    DATETIME     NOT NULL COMMENT '结束时间',
    cycle_type  VARCHAR(20)  NOT NULL DEFAULT 'PERIOD' COMMENT '周期类型:MONTHLY自然月 PERIOD活动期',
    config      JSON         DEFAULT NULL COMMENT '活动级配置(JSON)',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态:1启用 0停用',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    KEY idx_activity_time (start_time, end_time),
    KEY idx_activity_status (status)
) ENGINE = InnoDB COMMENT ='签到活动';

-- 签到记录表(核心表)
CREATE TABLE checkin_record (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    player_id    BIGINT   NOT NULL COMMENT '玩家ID',
    activity_id  BIGINT   NOT NULL COMMENT '活动ID',
    checkin_date DATE     NOT NULL COMMENT '签到日期',
    streak       INT      NOT NULL DEFAULT 1 COMMENT '当日连续签到天数',
    created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_checkin (player_id, activity_id, checkin_date),
    CONSTRAINT fk_checkin_player FOREIGN KEY (player_id) REFERENCES player (id),
    CONSTRAINT fk_checkin_activity FOREIGN KEY (activity_id) REFERENCES activity (id)
) ENGINE = InnoDB COMMENT ='签到记录';

-- 奖励档位表
CREATE TABLE reward_config (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键',
    activity_id BIGINT       NOT NULL COMMENT '活动ID',
    day_no      INT          NOT NULL COMMENT '触发档位(连续第N天)',
    reward_meta JSON         DEFAULT NULL COMMENT '奖励内容(JSON)',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_reward (activity_id, day_no),
    CONSTRAINT fk_reward_activity FOREIGN KEY (activity_id) REFERENCES activity (id)
) ENGINE = InnoDB COMMENT ='奖励档位';