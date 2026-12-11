package com.juitlearn.example.unit17c.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 商品（資料表 product）。 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 商品名稱。 */
    @Column(nullable = false, length = 100)
    private String name;

    /** 單價（decimal(10,2)）。 */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    /** 庫存數量。 */
    @Column(nullable = false)
    private int quantity;

    /** 是否上架；下架商品不會出現在公開列表。 */
    @Column(nullable = false)
    private boolean online;

    /** 商品說明。 */
    @Column(length = 500)
    private String description;
}
