package com.juitlearn.example.unit17c.controller;

import com.juitlearn.example.unit17c.dto.OrderRequest;
import com.juitlearn.example.unit17c.dto.OrderResponse;
import com.juitlearn.example.unit17c.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 訂單 API（需登入；會員 id 一律取自 JWT，不信任前端傳來的 userId）。 */
@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "結帳與我的訂單（需登入）")
public class OrderController {

    /** 訂單業務邏輯。 */
    private final OrderService orderService;

    /**
     * 建立 Controller。
     *
     * @param orderService 訂單服務
     */
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * 結帳建立訂單。
     *
     * @param auth 目前登入者（principal 為會員 id）
     * @param request 購買品項
     * @return 新訂單
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "結帳（單一 Transaction，庫存不足回 409 並整筆回滾）")
    public OrderResponse create(Authentication auth, @Valid @RequestBody OrderRequest request) {
        return orderService.checkout(Long.valueOf(auth.getName()), request);
    }

    /**
     * 我的訂單。
     *
     * @param auth 目前登入者
     * @return 訂單清單
     */
    @GetMapping
    @Operation(summary = "我的訂單")
    public List<OrderResponse> mine(Authentication auth) {
        return orderService.listMine(Long.valueOf(auth.getName()));
    }

    /**
     * 訂單明細（只能看自己的）。
     *
     * @param auth 目前登入者
     * @param id 訂單 id
     * @return 訂單
     */
    @GetMapping("/{id}")
    @Operation(summary = "訂單明細（別人的訂單回 403）")
    public OrderResponse get(Authentication auth, @PathVariable Long id) {
        return orderService.getMine(Long.valueOf(auth.getName()), id);
    }
}
