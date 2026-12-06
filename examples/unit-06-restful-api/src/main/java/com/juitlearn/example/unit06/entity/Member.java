package com.juitlearn.example.unit06.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 會員資料存取物件（Entity）。
 * 對應資料庫的 member 資料表。改用 Lombok 的 {@code @Getter}／
 * {@code @Setter} 自動產生存取方法；JPA 要求的無參數建構子由
 * {@code @NoArgsConstructor} 產生（權限設為 protected，不對外開放）。
 * Entity 故意不用 {@code @Data}：它一併產生的 equals/hashCode 在 JPA
 * 延遲載入關聯時容易誤判，詳見 docs/unit-03b-lombok 的說明。
 */
@Entity
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member {

    /** 會員主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 會員姓名。 */
    private String name;

    /** 會員 Email。 */
    private String email;

    /**
     * 建立一筆新的會員資料（尚未指定 id，由資料庫產生）。
     *
     * @param name  會員姓名
     * @param email 會員 Email
     */
    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
