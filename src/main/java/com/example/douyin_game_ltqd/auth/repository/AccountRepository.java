package com.example.douyin_game_ltqd.auth.repository;

import com.example.douyin_game_ltqd.auth.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * 登录账号数据访问
 */
public interface AccountRepository extends JpaRepository<Account, Long> {

    /** 按账号查询 */
    Optional<Account> findByUsername(String username);

    /** 判断账号是否已存在 */
    boolean existsByUsername(String username);
}