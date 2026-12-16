package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.PageResponse;
import com.juitlearn.capstone.dto.ProductResponse;
import com.juitlearn.capstone.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 商品瀏覽 API（公開，不需要 token）。 */
@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "商品瀏覽（公開）")
@SecurityRequirements
public class ProductController {

    /** 商品業務邏輯。 */
    private final ProductService productService;

    /**
     * 建立 Controller。
     *
     * @param productService 商品服務
     */
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 上架商品分頁搜尋。
     *
     * @param keyword 關鍵字
     * @param category 只看這個分類 id；不帶為不限
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數
     * @return 分頁結果
     */
    @GetMapping
    @Operation(summary = "上架商品分頁搜尋")
    public PageResponse<ProductResponse> list(@RequestParam(defaultValue = "") String keyword,
                                              @RequestParam(required = false) Long category,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "6") int size) {
        return productService.search(keyword, category, page, size);
    }

    /**
     * 商品詳情。
     *
     * @param id 商品 id
     * @return 商品
     */
    @GetMapping("/{id}")
    @Operation(summary = "商品詳情（下架視為 404）")
    public ProductResponse get(@PathVariable Long id) {
        return productService.get(id);
    }
}
