package com.example.douyin_game_ltqd.entity;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 签到活动
 */
@Entity
@Table(name = "activity")
@Getter
@Setter
@NoArgsConstructor
public class Activity {

    /** 主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 活动名称 */
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    /** 开始时间 */
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    /** 结束时间 */
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    /** 周期类型:MONTHLY 自然月,PERIOD 活动期(表结构 VARCHAR(20)) */
    @Column(name = "cycle_type", nullable = false, length = 20)
    private String cycleType;

    /** 活动级配置(JSON 字符串) */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "config", columnDefinition = "json")
    private String config;

    /** 状态:1 启用,0 停用(表结构 TINYINT) */
    @Column(name = "status", nullable = false)
    private Byte status;

    /** 创建时间(由数据库 DEFAULT 维护) */
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间(由数据库 ON UPDATE 维护) */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}