package com.example.douyin_game_ltqd.repository;

import com.example.douyin_game_ltqd.entity.Player;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 玩家数据访问
 */
public interface PlayerRepository extends JpaRepository<Player, Long> {

    /** 按抖音平台唯一标识查询 */
    Optional<Player> findByOpenId(String openId);

    /** 判断某个平台标识是否已存在 */
    boolean existsByOpenId(String openId);
}