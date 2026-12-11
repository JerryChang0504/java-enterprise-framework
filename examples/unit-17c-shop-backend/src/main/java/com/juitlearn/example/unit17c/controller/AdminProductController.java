package com.juitlearn.example.unit17c.controller;

import com.juitlearn.example.unit17c.dto.OnlineRequest;
import com.juitlearn.example.unit17c.dto.ProductRequest;
import com.juitlearn.example.unit17c.dto.ProductResponse;
import com.juitlearn.example.unit17c.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 後台商品管理 API（只有 ADMIN；授權規則在 SecurityConfig）。 */
@RestController
@RequestMapping("/api/admin/products")
@Tag(name = "Admin Products", description = "後台商品管理（ADMIN）")
public class AdminProductController {

    /** 商品業務邏輯。 */
    private final ProductService productService;

    /**
     * 建立 Controller。
     *
     * @param productService 商品服務
     */
    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * 列出全部商品（含下架）。這支不在期末規格 §4，是為了讓後台能看到下架商品而加的。
     *
     * @return 商品清單
     */
    @GetMapping
    @Operation(summary = "全部商品（含下架）")
    public List<ProductResponse> list() {
        return productService.listAll();
    }

    /**
     * 新增商品。
     *
     * @param request 商品資料
     * @return 新商品
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "新增商品")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.create(request);
    }

    /**
     * 修改商品。
     *
     * @param id 商品 id
     * @param request 新資料
     * @return 修改後商品
     */
    @PutMapping("/{id}")
    @Operation(summary = "修改商品")
    public ProductResponse update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return productService.update(id, request);
    }

    /**
     * 上/下架。
     *
     * @param id 商品 id
     * @param request 是否上架
     * @return 修改後商品
     */
    @PatchMapping("/{id}/online")
    @Operation(summary = "上/下架")
    public ProductResponse setOnline(@PathVariable Long id, @RequestBody OnlineRequest request) {
        return productService.setOnline(id, request.isOnline());
    }
}
