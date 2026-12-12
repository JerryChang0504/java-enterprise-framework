package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.AdminOrderResponse;
import com.juitlearn.capstone.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 後台訂單查詢 API（只有 ADMIN；授權規則在 SecurityConfig 的 /api/admin/**）。 */
@RestController
@RequestMapping("/api/admin/orders")
@Tag(name = "Admin Orders", description = "後台訂單查詢（ADMIN）")
public class AdminOrderController {
    /** 訂單業務邏輯。 */
    private final OrderService orderService;

    /**
     * 建立 Controller。
     *
     * @param orderService 訂單服務
     */
    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 列出所有會員的訂單，新的在前。這支不在期末規格 §4，是為了讓後台看到交易狀況而加的。
     *
     * @return 全部訂單
     */
    @GetMapping
    @Operation(summary = "全部訂單（含下單會員）")
    public List<AdminOrderResponse> list() {
        return orderService.listAll();
    }
}
