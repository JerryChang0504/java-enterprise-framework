package com.juitlearn.example.unit04.service;

import com.juitlearn.example.unit04.entity.Product;
import com.juitlearn.example.unit04.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 商品的業務邏輯層（Service），包夾在 Controller 與 Repository 之間，
 * 示範標準分層架構裡「商業邏輯」該放的位置。
 */
@Service
public class ProductService {

    /** 商品的資料存取介面，由容器注入。 */
    private final ProductRepository productRepository;

    /**
     * 建構子注入：{@link ProductRepository} 由 Spring 容器建立並傳入。
     *
     * @param productRepository 商品的資料存取介面
     */
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * 查詢所有商品。
     *
     * @return 商品清單
     */
    public List<Product> listAll() {
        return productRepository.findAll();
    }

    /**
     * 新增一筆商品。
     *
     * @param name  商品名稱
     * @param price 商品價格
     * @return 儲存後的商品（含資料庫產生的 id）
     */
    public Product create(String name, Double price) {
        return productRepository.save(new Product(name, price));
    }

    /**
     * 依 id 刪除商品。
     *
     * @param id 要刪除的商品 id
     */
    public void delete(Long id) {
        productRepository.deleteById(id);
    }
}
