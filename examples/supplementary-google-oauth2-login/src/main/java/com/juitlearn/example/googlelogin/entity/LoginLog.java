package com.juitlearn.example.googlelogin.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 登入紀錄：每次 Google 登入成功新增一筆，對應資料表 login_log。
 */
@Entity
@Table(name = "login_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginLog {

    /** 主鍵（自動遞增） */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登入的使用者（多筆紀錄對一位使用者） */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    /** 登入時間 */
    @Column(name = "login_at", nullable = false)
    private LocalDateTime loginAt;

    /** 來源 IP */
    @Column(name = "ip_address")
    private String ipAddress;

    /** 瀏覽器 User-Agent */
    @Column(name = "user_agent")
    private String userAgent;
}
