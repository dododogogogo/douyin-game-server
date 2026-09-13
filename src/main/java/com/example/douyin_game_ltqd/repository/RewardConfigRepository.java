package com.example.douyin_game_ltqd.repository;

import com.example.douyin_game_ltqd.entity.RewardConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * 奖励档位数据访问
 */
public interface RewardConfigRepository extends JpaRepository<RewardConfig, Long> {

    /** 按活动查询全部档位,按连续天数升序 */
    List<RewardConfig> findByActivityIdOrderByDayNoAsc(Long activityId);

    /** 判断某活动某档位是否已存在 */
    boolean existsByActivityIdAndDayNo(Long activityId, Integer dayNo);
}