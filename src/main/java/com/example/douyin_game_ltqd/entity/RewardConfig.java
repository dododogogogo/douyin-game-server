package com.example.douyin_game_ltqd.entity;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 奖励档位(连续第 N 天发放对应奖励)
 */
@Entity
@Table(name = "reward_config",
        uniqueConstraints = @UniqueConstraint(name = "uk_reward",
                columnNames = {"activity_id", "day_no"}))
@Getter
@Setter
@NoArgsConstructor
public class RewardConfig {

    /** 主键 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 关联活动 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "activity_id", nullable = false)
    private Activity activity;

    /** 触发档位(连续第 N 天) */
    @Column(name = "day_no", nullable = false)
    private Integer dayNo;

    /** 奖励内容(JSON 字符串) */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "reward_meta", columnDefinition = "json")
    private String rewardMeta;

    /** 创建时间(由数据库 DEFAULT 维护) */
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    /** 更新时间(由数据库 ON UPDATE 维护) */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}