package com.juitlearn.example.unit18.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.juitlearn.example.unit18.entity.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

/**
 * ProductRepository 測試（@DataJpaTest：內嵌 H2、每個測試結束自動回滾）。
 */
@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class ProductRepositoryTest {

    /** 被測 Repository。 */
    @Autowired
    private ProductRepository repository;

    /** 每個測試前先放三筆資料：兩筆上架、一筆下架。 */
    @BeforeEach
    void setUp() {
        repository.save(new Product(null, "Wireless Mouse", null, new BigDecimal("399.00"), 10, true));
        repository.save(new Product(null, "Mechanical Keyboard", null, new BigDecimal("1890.00"), 5, true));
        repository.save(new Product(null, "Old Mouse", null, new BigDecimal("100.00"), 0, false));
    }

    /** 不分大小寫比對名稱，且排除下架商品。 */
    @Test
    @DisplayName("關鍵字搜尋：不分大小寫，且不含下架商品")
    void searchIgnoreCaseAndExcludeOffline() {
        Page<Product> page = repository.findByOnlineTrueAndNameContainingIgnoreCase("MOUSE", PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Product::getName).containsExactly("Wireless Mouse");
    }

    /** 空字串關鍵字等於不過濾，只回上架商品。 */
    @Test
    @DisplayName("空關鍵字：回傳所有上架商品")
    void emptyKeywordReturnsAllOnline() {
        Page<Product> page = repository.findByOnlineTrueAndNameContainingIgnoreCase("", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }
}
