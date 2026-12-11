package com.juitlearn.example.unit17c.service;

import com.juitlearn.example.unit17c.dto.PageResponse;
import com.juitlearn.example.unit17c.dto.ProductRequest;
import com.juitlearn.example.unit17c.dto.ProductResponse;
import com.juitlearn.example.unit17c.entity.Product;
import com.juitlearn.example.unit17c.exception.NotFoundException;
import com.juitlearn.example.unit17c.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 商品查詢（公開）與後台管理。 */
@Service
public class ProductService {

    /** 商品資料存取。 */
    private final ProductRepository products;

    /**
     * 建立服務。
     *
     * @param products 商品資料存取
     */
    public ProductService(ProductRepository products) {
        this.products = products;
    }

    /**
     * 上架商品分頁搜尋。
     *
     * @param keyword 關鍵字，可為 null
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數
     * @return 分頁結果
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String keyword, int page, int size) {
        var result = products.findByOnlineTrueAndNameContainingIgnoreCase(keyword == null ? "" : keyword,
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by("id")));
        return PageResponse.from(result.map(ProductResponse::from));
    }

    /**
     * 取得上架商品詳情；下架視為不存在。
     *
     * @param id 商品 id
     * @return 商品
     * @throws NotFoundException 找不到或已下架時
     */
    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return products.findById(id).filter(Product::isOnline).map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("找不到商品"));
    }

    /**
     * 後台：列出全部商品（含下架）。
     *
     * @return 商品清單
     */
    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return products.findAll(Sort.by("id")).stream().map(ProductResponse::from).toList();
    }

    /**
     * 後台：新增商品（預設上架）。
     *
     * @param req 商品資料
     * @return 新商品
     */
    @Transactional
    public ProductResponse create(ProductRequest req) {
        Product p = new Product(null, req.getName(), req.getPrice(), req.getQuantity(), true, req.getDescription());
        return ProductResponse.from(products.save(p));
    }

    /**
     * 後台：修改商品。
     *
     * @param id 商品 id
     * @param req 新資料
     * @return 修改後商品
     * @throws NotFoundException 找不到商品時
     */
    @Transactional
    public ProductResponse update(Long id, ProductRequest req) {
        Product p = products.findById(id).orElseThrow(() -> new NotFoundException("找不到商品"));
        p.setName(req.getName());
        p.setPrice(req.getPrice());
        p.setQuantity(req.getQuantity());
        p.setDescription(req.getDescription());
        return ProductResponse.from(p);
    }

    /**
     * 後台：上/下架。
     *
     * @param id 商品 id
     * @param online 是否上架
     * @return 修改後商品
     * @throws NotFoundException 找不到商品時
     */
    @Transactional
    public ProductResponse setOnline(Long id, boolean online) {
        Product p = products.findById(id).orElseThrow(() -> new NotFoundException("找不到商品"));
        p.setOnline(online);
        return ProductResponse.from(p);
    }
}
