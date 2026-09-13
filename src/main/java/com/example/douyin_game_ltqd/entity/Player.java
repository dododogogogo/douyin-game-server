package com.example.douyin_game_ltqd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 玩家
 */
@Entity
@Table(name = "player")
@Getter
@Setter
@NoArgsConstructor
public class Player {

    /** 主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 抖音平台唯一标识 */
    @Column(name = "open_id", nullable = false, unique = true, length = 64)
    private String openId;

    /** 昵称 */
    @Column(name = "nickname", length = 64)
    private String nickname;

    /** 头像地址 */
    @Column(name = "avatar_url", length = 255)
    private String avatarUrl;

    /** 状态:1 启用,0 禁用(表结构 TINYINT) */
    @Column(name = "status", nullable = false)
    private Byte status;

    /** 创建时间(由数据库 DEFAULT 维护) */
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间(由数据库 ON UPDATE 维护) */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}