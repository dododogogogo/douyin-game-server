package com.example.douyin_game_ltqd.repository;

import com.example.douyin_game_ltqd.entity.CheckinRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 签到记录数据访问
 */
public interface CheckinRecordRepository extends JpaRepository<CheckinRecord, Long> {

    /** 查询某玩家在某活动某一天是否有签到记录 */
    Optional<CheckinRecord> findByPlayerIdAndActivityIdAndCheckinDate(
            Long playerId, Long activityId, LocalDate checkinDate);

    /** 判断某玩家在某个活动某一天是否已签到(防重复签到) */
    boolean existsByPlayerIdAndActivityIdAndCheckinDate(
            Long playerId, Long activityId, LocalDate checkinDate);

    /** 查询某玩家在某活动的全部记录,按签到日期倒序 */
    List<CheckinRecord> findByPlayerIdAndActivityIdOrderByCheckinDateDesc(
            Long playerId, Long activityId);

    /** 查询某玩家在某活动的最近一条签到记录(用于计算 streak) */
    Optional<CheckinRecord> findTopByPlayerIdAndActivityIdOrderByCheckinDateDesc(
            Long playerId, Long activityId);
}