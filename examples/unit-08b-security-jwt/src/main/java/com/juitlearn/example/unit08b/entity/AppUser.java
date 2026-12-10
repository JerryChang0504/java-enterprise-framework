package com.juitlearn.example.unit08b.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 可以登入系統的使用者；密碼只存 BCrypt 雜湊，不存明碼。 */
@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登入帳號，不可重複。 */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /** 密碼的 BCrypt 雜湊值。 */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** 角色（USER 或 ADMIN）。 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}
