package com.juitlearn.capstone.dto;

import com.juitlearn.capstone.entity.Category;
import com.juitlearn.capstone.entity.Product;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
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

    /** 分類標籤（依 id 排序）。 */
    private List<CategoryResponse> categories;

    /**
     * 由 Entity 轉成回應。
     *
     * @param p 商品 Entity
     * @return 回應物件
     */
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getPrice(), p.getQuantity(), p.isOnline(),
                p.getDescription(),
                p.getCategories().stream().sorted(Comparator.comparing(Category::getId))
                        .map(CategoryResponse::from).toList());
    }
}
