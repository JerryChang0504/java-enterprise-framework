package com.juitlearn.example.unit18.repository;

import com.juitlearn.example.unit18.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 商品資料存取介面（Spring Data JPA）。
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 查詢「已上架」且名稱包含關鍵字（不分大小寫）的商品，支援分頁。
     *
     * @param keyword  名稱關鍵字，空字串代表不過濾
     * @param pageable 分頁與排序條件
     * @return 符合條件的商品分頁結果
     */
    Page<Product> findByOnlineTrueAndNameContainingIgnoreCase(String keyword, Pageable pageable);
}
