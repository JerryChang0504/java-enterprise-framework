package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.ShopOrder;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 訂單資料存取。 */
public interface ShopOrderRepository extends JpaRepository<ShopOrder, Long> {

    /**
     * 查詢某會員的訂單，新的在前。
     *
     * @param userId 會員 id
     * @return 訂單清單
     */
    List<ShopOrder> findByUserIdOrderByIdDesc(Long userId);

    /**
     * 查詢所有訂單，新的在前（後台用）。
     *
     * @return 訂單清單
     */
    List<ShopOrder> findAllByOrderByIdDesc();
}
