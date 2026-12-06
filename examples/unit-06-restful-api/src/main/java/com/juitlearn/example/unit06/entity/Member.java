package com.juitlearn.example.unit06.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * 會員資料存取物件（Entity）。
 * 對應資料庫的 member 資料表。
 */
@Entity
public class Member {

    /** 會員主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 會員姓名。 */
    private String name;

    /** 會員 Email。 */
    private String email;

    /** JPA 要求的無參數建構子，不對外開放。 */
    protected Member() {
    }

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

    /**
     * 取得會員 id。
     *
     * @return 會員主鍵
     */
    public Long getId() {
        return id;
    }

    /**
     * 取得會員姓名。
     *
     * @return 會員姓名
     */
    public String getName() {
        return name;
    }

    /**
     * 更新會員姓名。
     *
     * @param name 新的姓名
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 取得會員 Email。
     *
     * @return 會員 Email
     */
    public String getEmail() {
        return email;
    }

    /**
     * 更新會員 Email。
     *
     * @param email 新的 Email
     */
    public void setEmail(String email) {
        this.email = email;
    }
}
