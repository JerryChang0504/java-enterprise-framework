package com.juitlearn.example.totp.entity;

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
 * 使用者：帳號密碼加上 TOTP 設定，對應資料表 app_user。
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

    /** 登入帳號（唯一） */
    @Column(nullable = false, unique = true)
    private String username;

    /** 密碼的 BCrypt 雜湊（不存明碼） */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    /** TOTP 共享密鑰（Base32）；尚未綁定為 null。示範用明碼存放，正式環境應加密 */
    @Column(name = "totp_secret")
    private String totpSecret;

    /** 是否已啟用 TOTP 雙因素認證 */
    @Column(name = "totp_enabled", nullable = false)
    private boolean totpEnabled;

    /** 建立時間 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
