package com.juitlearn.example.unit04.repository;

import com.juitlearn.example.unit04.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 商品的資料存取介面（Repository）。
 * 繼承 {@link JpaRepository} 就自動擁有新增／查詢／修改／刪除等基本方法，不用自己寫 SQL。
 */
public interface ProductRepository extends JpaRepository<Product, Long> {
}
