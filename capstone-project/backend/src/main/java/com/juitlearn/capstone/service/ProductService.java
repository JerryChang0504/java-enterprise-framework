package com.juitlearn.capstone.service;

import com.juitlearn.capstone.dto.PageResponse;
import com.juitlearn.capstone.dto.ProductRequest;
import com.juitlearn.capstone.dto.ProductResponse;
import com.juitlearn.capstone.entity.Category;
import com.juitlearn.capstone.entity.Product;
import com.juitlearn.capstone.exception.NotFoundException;
import com.juitlearn.capstone.repository.CategoryRepository;
import com.juitlearn.capstone.repository.ProductRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 商品查詢（公開）與後台管理。 */
@Service
public class ProductService {

    /** 商品資料存取。 */
    private final ProductRepository products;

    /** 分類資料存取。 */
    private final CategoryRepository categories;

    /**
     * 建立服務。
     *
     * @param products 商品資料存取
     * @param categories 分類資料存取
     */
    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    /**
     * 上架商品分頁搜尋。
     *
     * @param keyword 關鍵字，可為 null
     * @param categoryId 只看這個分類；null 為不限
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數
     * @return 分頁結果
     */
    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> search(String keyword, Long categoryId, int page, int size) {
        var result = products.search(keyword == null ? "" : keyword, categoryId,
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
        p.setCategories(resolveCategories(req.getCategoryIds()));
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
        p.setCategories(resolveCategories(req.getCategoryIds()));
        return ProductResponse.from(p);
    }

    /**
     * 把請求裡的分類 id 換成分類 Entity；null 或空清單代表沒有標籤。
     *
     * @param ids 分類 id 清單
     * @return 分類集合
     * @throws NotFoundException 有 id 找不到對應分類時
     */
    private Set<Category> resolveCategories(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return new HashSet<>();
        }
        Set<Long> wanted = new HashSet<>(ids);
        List<Category> found = categories.findAllById(wanted);
        if (found.size() != wanted.size()) {
            throw new NotFoundException("有些分類不存在");
        }
        return new HashSet<>(found);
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
