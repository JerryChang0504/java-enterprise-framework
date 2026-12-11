package com.juitlearn.example.unit17c.repository;

import com.juitlearn.example.unit17c.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/** 商品資料存取。 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 查詢上架商品，名稱包含關鍵字（不分大小寫），支援分頁。
     *
     * @param keyword 關鍵字（空字串代表全部）
     * @param pageable 分頁條件
     * @return 一頁商品
     */
    Page<Product> findByOnlineTrueAndNameContainingIgnoreCase(String keyword, Pageable pageable);
}
