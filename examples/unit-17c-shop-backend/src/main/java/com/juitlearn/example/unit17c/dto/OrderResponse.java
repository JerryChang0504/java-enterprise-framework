package com.juitlearn.example.unit17c.dto;

import com.juitlearn.example.unit17c.entity.ShopOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 訂單回應。 */
@Getter
@AllArgsConstructor
public class OrderResponse {

    /** 訂單 id。 */
    private Long id;

    /** 訂單狀態。 */
    private String status;

    /** 建立時間。 */
    private LocalDateTime createdAt;

    /** 總金額。 */
    private BigDecimal totalAmount;

    /** 訂單明細。 */
    private List<Line> items;

    /** 訂單明細一列。 */
    @Getter
    @AllArgsConstructor
    public static class Line {

        /** 商品 id。 */
        private Long productId;

        /** 商品名稱。 */
        private String productName;

        /** 數量。 */
        private int quantity;

        /** 下單當下單價。 */
        private BigDecimal unitPrice;
    }

    /**
     * 由 Entity 轉成回應。
     *
     * @param o 訂單 Entity
     * @return 回應物件
     */
    public static OrderResponse from(ShopOrder o) {
        List<Line> lines = o.getItems().stream()
                .map(i -> new Line(i.getProduct().getId(), i.getProduct().getName(), i.getQuantity(), i.getUnitPrice()))
                .toList();
        return new OrderResponse(o.getId(), o.getStatus(), o.getCreatedAt(), o.getTotalAmount(), lines);
    }
}
