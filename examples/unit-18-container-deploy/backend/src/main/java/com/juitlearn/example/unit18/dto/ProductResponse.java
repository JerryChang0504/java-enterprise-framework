package com.juitlearn.example.unit18.dto;

import com.juitlearn.example.unit18.entity.Product;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 回傳給前端的商品資料。
 */
@Getter
@AllArgsConstructor
public class ProductResponse {

    /** 商品主鍵。 */
    private Long id;

    /** 商品名稱。 */
    private String name;

    /** 商品說明。 */
    private String description;

    /** 商品單價。 */
    private BigDecimal price;

    /** 庫存數量。 */
    private int quantity;

    /**
     * 由 Entity 轉成回應物件。
     *
     * @param product 商品 Entity
     * @return 回應 DTO
     */
    public static ProductResponse from(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getQuantity());
    }
}
