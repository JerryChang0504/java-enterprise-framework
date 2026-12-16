package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 商品資料存取。 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * 查詢上架商品：名稱包含關鍵字（不分大小寫），並可只看某個分類，支援分頁。
     *
     * @param keyword 關鍵字（空字串代表全部）
     * @param categoryId 分類 id（null 代表不限分類）
     * @param pageable 分頁條件
     * @return 一頁商品
     */
    @Query(value = "select p from Product p where p.online = true"
            + " and lower(p.name) like lower(concat('%', :keyword, '%'))"
            + " and (:categoryId is null or exists (select 1 from p.categories c where c.id = :categoryId))",
            countQuery = "select count(p) from Product p where p.online = true"
            + " and lower(p.name) like lower(concat('%', :keyword, '%'))"
            + " and (:categoryId is null or exists (select 1 from p.categories c where c.id = :categoryId))")
    Page<Product> search(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, Pageable pageable);

    /**
     * 依 id 查詢並加上「悲觀寫入鎖」（SQL 的 SELECT ... FOR UPDATE）。
     * 結帳時用它，讓同一商品的並行扣庫存排隊執行，不會兩個人都讀到舊庫存而超賣。
     *
     * @param id 商品 id
     * @return 商品（交易結束前，其他交易不能修改這一列）
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);
}
