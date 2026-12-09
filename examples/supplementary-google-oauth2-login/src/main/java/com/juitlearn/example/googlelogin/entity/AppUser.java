package com.juitlearn.example.googlelogin.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 本地使用者：每位 Google 帳號首次登入時建立一筆，對應資料表 app_user。
 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    /** 主鍵（自動遞增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Google 帳號唯一識別碼（ID Token 的 sub claim），不會變動，用來辨識同一人 */
    @Column(name = "google_sub", nullable = false, unique = true)
    private String googleSub;

    /** Google 帳號 Email */
    @Column(nullable = false)
    private String email;

    /** 顯示名稱 */
    private String name;

    /** 大頭貼網址 */
    @Column(name = "picture_url")
    private String pictureUrl;

    /** 本地角色：ADMIN 或 USER */
    @Column(nullable = false)
    private String role;

    /** 首次登入時間 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 最近登入時間 */
    @Column(name = "last_login_at", nullable = false)
    private LocalDateTime lastLoginAt;
}
