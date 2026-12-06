package com.juitlearn.example.unit04.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 商品資料存取物件（Entity），對應資料庫的 product 資料表。
 * 改用 Lombok 的 {@code @Getter} 自動產生取值方法；JPA 要求的無參數建構子
 * 由 {@code @NoArgsConstructor} 產生（權限設為 protected，外部不直接使用）。
 * Entity 故意不用 {@code @Data}：它一併產生的 equals/hashCode 在 JPA
 * 延遲載入關聯時容易誤判，詳見 docs/unit-03b-lombok 的說明。
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

    /** 商品主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商品名稱。 */
    private String name;
    /** 商品價格。 */
    private Double price;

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
}
