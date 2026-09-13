package com.example.douyin_game_ltqd.auth.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 登录账号(账号密码登录,与抖音身份解耦;player_id 预留后续联动)
 */
@Entity
@Table(name = "account")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    /** 主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登录账号 */
    @Column(name = "username", nullable = false, unique = true, length = 64)
    private String username;

    /** BCrypt 密码哈希 */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** 关联玩家ID(预留) */
    @Column(name = "player_id")
    private Long playerId;

    /** 状态:1 启用,0 禁用 */
    @Column(name = "status", nullable = false)
    private Byte status;

    /** 创建时间(由数据库 DEFAULT 维护) */
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间(由数据库 ON UPDATE 维护) */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}