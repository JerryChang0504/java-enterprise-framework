package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.Category;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 分類資料存取。 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * 全部分類，依 id 由小到大。
     *
     * @return 分類清單
     */
    List<Category> findAllByOrderByIdAsc();

    /**
     * 名稱是否已存在。
     *
     * @param name 分類名稱
     * @return 已存在時為 true
     */
    boolean existsByName(String name);

    /**
     * 名稱是否已被「別的」分類使用（改名時用）。
     *
     * @param name 分類名稱
     * @param id 要排除的分類 id
     * @return 已被別的分類使用時為 true
     */
    boolean existsByNameAndIdNot(String name, Long id);

    /**
     * 刪除分類前，先把它從所有商品上拿掉（刪掉中間表 product_category 的對應列）。
     *
     * @param id 分類 id
     */
    @Modifying
    @Query(value = "delete from product_category where category_id = :id", nativeQuery = true)
    void detachFromProducts(@Param("id") Long id);
}
