package com.example.douyin_game_ltqd.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到记录(核心表)
 */
@Entity
@Table(name = "checkin_record",
        uniqueConstraints = @UniqueConstraint(name = "uk_checkin",
                columnNames = {"player_id", "activity_id", "checkin_date"}))
@Getter
@Setter
@NoArgsConstructor
public class CheckinRecord {

    /** 主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联玩家 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    /** 关联活动 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    /** 签到日期 */
    @Column(name = "checkin_date", nullable = false)
    private LocalDate checkinDate;

    /** 当日连续签到天数 */
    @Column(name = "streak", nullable = false)
    private Integer streak;

    /** 创建时间(由数据库 DEFAULT 维护) */
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间(由数据库 ON UPDATE 维护) */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}