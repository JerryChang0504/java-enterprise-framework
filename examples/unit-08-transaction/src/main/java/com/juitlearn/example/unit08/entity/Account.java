package com.juitlearn.example.unit08.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

/**
 * 帳戶資料存取物件（Entity）。
 * 主鍵直接用帳戶持有人名稱（owner），不另外產生流水號 id。
 */
@Entity
public class Account {

    /** 帳戶持有人名稱，同時也是主鍵。 */
    @Id
    private String owner;

    /** 帳戶餘額。 */
    private Integer balance;

    /** JPA 要求的無參數建構子，不對外開放。 */
    protected Account() {
    }

    /**
     * 建立一筆新的帳戶資料。
     *
     * @param owner   帳戶持有人名稱（主鍵）
     * @param balance 初始餘額
     */
    public Account(String owner, Integer balance) {
        this.owner = owner;
        this.balance = balance;
    }

    /**
     * 取得帳戶持有人名稱。
     *
     * @return 帳戶持有人名稱
     */
    public String getOwner() {
        return owner;
    }

    /**
     * 取得帳戶餘額。
     *
     * @return 帳戶餘額
     */
    public Integer getBalance() {
        return balance;
    }

    /**
     * 更新帳戶餘額。
     *
     * @param balance 新的餘額
     */
    public void setBalance(Integer balance) {
        this.balance = balance;
    }
}
