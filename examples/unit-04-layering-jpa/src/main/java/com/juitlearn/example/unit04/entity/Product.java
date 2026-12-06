package com.juitlearn.example.unit04.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * 商品資料存取物件（Entity），對應資料庫的 product 資料表。
 */
@Entity
public class Product {

    /** 商品主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商品名稱。 */
    private String name;
    /** 商品價格。 */
    private Double price;

    /** JPA 要求必須有的無參數建構子，外部不直接使用。 */
    protected Product() {
    }

    /**
     * 建立一筆新的商品資料。
     *
     * @param name  商品名稱
     * @param price 商品價格
     */
    public Product(String name, Double price) {
        this.name = name;
        this.price = price;
    }

    /**
     * 取得商品主鍵。
     *
     * @return 商品 id
     */
    public Long getId() {
        return id;
    }

    /**
     * 取得商品名稱。
     *
     * @return 商品名稱
     */
    public String getName() {
        return name;
    }

    /**
     * 取得商品價格。
     *
     * @return 商品價格
     */
    public Double getPrice() {
        return price;
    }
}
