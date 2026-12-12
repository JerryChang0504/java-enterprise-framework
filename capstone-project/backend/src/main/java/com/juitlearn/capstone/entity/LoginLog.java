package com.juitlearn.capstone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 登入紀錄（資料表 login_log）：每次登入嘗試一筆，成功與失敗都記。 */
@Entity
@Table(name = "login_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginLog {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 嘗試登入的 Email（已正規化）；帳號不存在時也會記，所以不設外鍵。 */
    @Column(nullable = false, length = 100)
    private String email;

    /** 是否登入成功。 */
    @Column(nullable = false)
    private boolean success;

    /** 失敗原因（UNKNOWN_EMAIL 或 BAD_PASSWORD）；成功時為空。 */
    @Column(length = 30)
    private String reason;

    /** 來源 IP。 */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /** 嘗試時間。 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
