package com.juitlearn.example.unit17c.dto;

import com.juitlearn.example.unit17c.entity.Product;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 商品回應。 */
@Getter
@AllArgsConstructor
public class ProductResponse {

    /** 商品 id。 */
    private Long id;

    /** 商品名稱。 */
    private String name;

    /** 單價。 */
    private BigDecimal price;

    /** 庫存。 */
    private int quantity;

    /** 是否上架。 */
    private boolean online;

    /** 商品說明。 */
    private String description;

    /**
     * 由 Entity 轉成回應。
     *
     * @param p 商品 Entity
     * @return 回應物件
     */
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getQuantity(), p.isOnline(),
                p.getDescription());
    }
}
