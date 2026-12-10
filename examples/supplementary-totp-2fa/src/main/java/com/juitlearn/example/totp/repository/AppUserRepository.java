package com.juitlearn.example.totp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juitlearn.example.totp.entity.AppUser;

/**
 * 使用者資料存取介面。
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * 依帳號查詢使用者。
     *
     * @param username 登入帳號
     * @return 找到則回傳使用者，否則為空
     */
    Optional<AppUser> findByUsername(String username);
}
