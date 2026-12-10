package com.juitlearn.example.unit18.controller;

import com.juitlearn.example.unit18.dto.PageResponse;
import com.juitlearn.example.unit18.dto.ProductRequest;
import com.juitlearn.example.unit18.dto.ProductResponse;
import com.juitlearn.example.unit18.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品 REST API。
 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "商品", description = "商品查詢與新增")
public class ProductController {

    /** 商品業務邏輯。 */
    private final ProductService service;

    /**
     * 建構子注入。
     *
     * @param service 商品業務邏輯
     */
    public ProductController(ProductService service) {
        this.service = service;
    }

    /**
     * 分頁查詢上架商品。
     *
     * @param keyword 名稱關鍵字（選填）
     * @param page    頁碼，從 0 開始
     * @param size    每頁筆數
     * @return 分頁結果
     */
    @GetMapping
    @Operation(summary = "分頁查詢上架商品", description = "可用 keyword 依名稱模糊搜尋（不分大小寫）")
    public PageResponse<ProductResponse> list(
            @Parameter(description = "名稱關鍵字") @RequestParam(required = false) String keyword,
            @Parameter(description = "頁碼，從 0 開始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每頁筆數，最大 50") @RequestParam(defaultValue = "10") int size) {
        return service.list(keyword, page, size);
    }

    /**
     * 查詢單一商品。
     *
     * @param id 商品主鍵
     * @return 商品資料；查無時回 404
     */
    @GetMapping("/{id}")
    @Operation(summary = "查詢單一商品")
    public ProductResponse get(@PathVariable Long id) {
        return service.findById(id);
    }

    /**
     * 新增商品。
     *
     * @param request 新增請求（會做欄位驗證）
     * @return 新增後的商品，HTTP 201
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "新增商品")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return service.create(request);
    }
}
