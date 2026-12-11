package com.juitlearn.example.unit17c.entity;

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

/** 商店會員（資料表 users）；密碼只存 BCrypt 雜湊。 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ShopUser {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 登入 Email，不可重複。 */
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /** 密碼的 BCrypt 雜湊值。 */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    /** 顯示姓名。 */
    @Column(nullable = false, length = 50)
    private String name;

    /** 角色。 */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}
