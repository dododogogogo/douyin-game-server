package com.example.douyin_game_ltqd.repository;

import com.example.douyin_game_ltqd.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 签到活动数据访问
 */
public interface ActivityRepository extends JpaRepository<Activity, Long> {

    /** 查询指定时间范围内启用(status=1)的活动 */
    List<Activity> findByStatusAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            Byte status, LocalDateTime nowStart, LocalDateTime nowEnd);
}