package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.CategoryResponse;
import com.juitlearn.capstone.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 分類查詢 API（公開，不需要 token）。 */
@RestController
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "商品分類（公開）")
@SecurityRequirements
public class CategoryController {

    /** 分類業務邏輯。 */
    private final CategoryService categoryService;

    /**
     * 建立 Controller。
     *
     * @param categoryService 分類服務
     */
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 列出全部分類。
     *
     * @return 分類清單
     */
    @GetMapping
    @Operation(summary = "全部分類")
    public List<CategoryResponse> list() {
        return categoryService.list();
    }
}
