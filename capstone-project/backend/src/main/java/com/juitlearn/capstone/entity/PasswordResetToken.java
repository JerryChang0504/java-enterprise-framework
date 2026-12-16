package com.juitlearn.capstone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 忘記密碼的一次性重設 token（資料表 password_reset_token）；只存雜湊，原文只出現在重設連結裡。 */
@Entity
@Table(name = "password_reset_token")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetToken {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 要重設密碼的會員。 */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_id")
    private ShopUser user;

    /** token 的 SHA-256 雜湊（十六進位）；資料庫外洩時也無法直接拿來重設密碼。 */
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    /** 到期時間；超過就不能使用。 */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /** 建立時間。 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
