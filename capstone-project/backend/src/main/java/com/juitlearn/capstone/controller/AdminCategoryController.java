package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.CategoryRequest;
import com.juitlearn.capstone.dto.CategoryResponse;
import com.juitlearn.capstone.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 後台分類管理 API（只有 ADMIN；授權規則在 SecurityConfig 的 /api/admin/**）。 */
@RestController
@RequestMapping("/api/admin/categories")
@Tag(name = "Admin Categories", description = "後台分類管理（ADMIN）")
public class AdminCategoryController {

    /** 分類業務邏輯。 */
    private final CategoryService categoryService;

    /**
     * 建立 Controller。
     *
     * @param categoryService 分類服務
     */
    public AdminCategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /**
     * 新增分類。
     *
     * @param request 分類資料
     * @return 新分類
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "新增分類（名稱重複回 409）")
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return categoryService.create(request);
    }

    /**
     * 修改分類名稱。
     *
     * @param id 分類 id
     * @param request 新名稱
     * @return 修改後分類
     */
    @PutMapping("/{id}")
    @Operation(summary = "修改分類名稱")
    public CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categoryService.update(id, request);
    }

    /**
     * 刪除分類（會先從所有商品上拿掉）。
     *
     * @param id 分類 id
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "刪除分類（商品不受影響，只是少了這個標籤）")
    public void delete(@PathVariable Long id) {
        categoryService.delete(id);
    }
}
