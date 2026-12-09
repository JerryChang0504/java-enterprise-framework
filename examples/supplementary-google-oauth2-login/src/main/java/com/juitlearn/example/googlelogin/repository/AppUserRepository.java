package com.juitlearn.example.googlelogin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.juitlearn.example.googlelogin.entity.AppUser;

/**
 * 使用者資料存取介面。
 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * 依 Google 帳號識別碼（sub）查詢使用者。
     *
     * @param googleSub ID Token 的 sub
     * @return 找到則回傳使用者，否則為空
     */
    Optional<AppUser> findByGoogleSub(String googleSub);
}
