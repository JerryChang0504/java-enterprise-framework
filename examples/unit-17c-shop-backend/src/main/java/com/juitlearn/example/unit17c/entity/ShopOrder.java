package com.juitlearn.example.unit17c.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** 訂單（資料表 orders；order 是 SQL 保留字，所以用複數）。 */
@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
public class ShopOrder {

    /** 主鍵，自動遞增。 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 下單的會員。 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private ShopUser user;

    /** 訂單總金額。 */
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    /** 訂單狀態（目前只有 CREATED）。 */
    @Column(nullable = false, length = 20)
    private String status;

    /** 建立時間。 */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 訂單明細。 */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();
}
