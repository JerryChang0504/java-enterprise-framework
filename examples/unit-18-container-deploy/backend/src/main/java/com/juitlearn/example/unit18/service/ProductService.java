package com.juitlearn.example.unit18.service;

import com.juitlearn.example.unit18.dto.PageResponse;
import com.juitlearn.example.unit18.dto.ProductRequest;
import com.juitlearn.example.unit18.dto.ProductResponse;
import com.juitlearn.example.unit18.entity.Product;
import com.juitlearn.example.unit18.exception.ProductNotFoundException;
import com.juitlearn.example.unit18.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 商品業務邏輯。
 */
@Service
public class ProductService {

    /** 每頁筆數上限，避免一次撈太多資料。 */
    static final int MAX_PAGE_SIZE = 50;

    /** 商品資料存取。 */
    private final ProductRepository repository;

    /**
     * 建構子注入（只有一個建構子，不需 @Autowired）。
     *
     * @param repository 商品資料存取
     */
    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    /**
     * 分頁查詢已上架商品，可依名稱關鍵字過濾。
     *
     * @param keyword 名稱關鍵字，null 視為空字串
     * @param page    頁碼（從 0 開始，負數視為 0）
     * @param size    每頁筆數（最小 1、最大 {@value #MAX_PAGE_SIZE}）
     * @return 分頁結果
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> list(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        String safeKeyword = keyword == null ? "" : keyword.trim();
        Page<Product> result = repository.findByOnlineTrueAndNameContainingIgnoreCase(
                safeKeyword, PageRequest.of(safePage, safeSize, Sort.by("id")));
        return new PageResponse<>(result.getContent().stream().map(ProductResponse::from).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    /**
     * 依主鍵查詢單一商品。
     *
     * @param id 商品主鍵
     * @return 商品資料
     * @throws ProductNotFoundException 查無商品時
     */
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return repository.findById(id).map(ProductResponse::from)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * 新增商品（預設為上架狀態）。
     *
     * @param request 新增請求
     * @return 新增後的商品資料
     */
    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product(null, request.getName(), request.getDescription(),
                request.getPrice(), request.getQuantity(), true);
        return ProductResponse.from(repository.save(product));
    }
}
