package com.juitlearn.capstone.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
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

    /** 分類標籤（多對多，中間表 product_category）；商品很少標籤，直接一起載入。 */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "product_category",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id"))
    private Set<Category> categories = new HashSet<>();

    /**
     * 建立沒有標籤的商品。
     *
     * @param id 主鍵
     * @param name 商品名稱
     * @param price 單價
     * @param quantity 庫存
     * @param online 是否上架
     * @param description 商品說明
     */
    public Product(Long id, String name, BigDecimal price, int quantity, boolean online, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.online = online;
        this.description = description;
    }
}
