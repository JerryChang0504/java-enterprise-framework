package com.juitlearn.example.googlelogin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juitlearn.example.googlelogin.entity.LoginLog;

/**
 * 登入紀錄資料存取介面。
 */
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {

    /**
     * 查詢某位使用者的登入紀錄，依登入時間由新到舊排序。
     *
     * @param userId 使用者主鍵
     * @return 登入紀錄清單
     */
    List<LoginLog> findByUserIdOrderByLoginAtDesc(Long userId);

    /**
     * 查詢最近 20 筆登入紀錄（全部使用者），依登入時間由新到舊排序。
     *
     * @return 登入紀錄清單
     */
    List<LoginLog> findTop20ByOrderByLoginAtDesc();
}
