package com.juitlearn.example.unit18.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 商品 Entity，對應資料庫的 product 資料表。
 */
@Entity
@Table(name = "product")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /** 商品主鍵（自動遞增）。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商品名稱。 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 商品說明。 */
    @Column(length = 500)
    private String description;

    /** 商品單價（兩位小數）。 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 庫存數量。 */
    @Column(nullable = false)
    private int quantity;

    /** 是否上架（false 表示下架，不會出現在列表）。 */
    @Column(name = "is_online", nullable = false)
    private boolean online;
}
