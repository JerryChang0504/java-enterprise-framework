package com.juitlearn.capstone.dto;

import com.juitlearn.capstone.entity.ShopOrder;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 後台訂單回應：比會員看到的訂單多了下單會員的資訊。 */
@Getter
@AllArgsConstructor
public class AdminOrderResponse {
    /** 訂單 id。 */
    private Long id;
    /** 下單會員 id。 */
    private Long userId;
    /** 下單會員 Email。 */
    private String userEmail;
    /** 下單會員姓名。 */
    private String userName;
    /** 訂單狀態。 */
    private String status;
    /** 建立時間。 */
    private LocalDateTime createdAt;
    /** 總金額。 */
    private BigDecimal totalAmount;
    /** 訂單明細。 */
    private List<OrderResponse.Line> items;

    /**
     * 由 Entity 轉成回應（需在 Transaction 內呼叫，會讀取 lazy 的會員）。
     *
     * @param o 訂單 Entity
     * @return 回應物件
     */
    public static AdminOrderResponse from(ShopOrder o) {
        OrderResponse base = OrderResponse.from(o);
        return new AdminOrderResponse(o.getId(), o.getUser().getId(), o.getUser().getEmail(), o.getUser().getName(),
                base.getStatus(), base.getCreatedAt(), base.getTotalAmount(), base.getItems());
    }
}
