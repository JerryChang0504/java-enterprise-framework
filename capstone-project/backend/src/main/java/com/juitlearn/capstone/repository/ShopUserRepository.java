package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.ShopUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** 會員資料存取。 */
public interface ShopUserRepository extends JpaRepository<ShopUser, Long> {

    /**
     * 依 Email 查詢會員。
     *
     * @param email 登入 Email
     * @return 找到的會員；找不到時為空
     */
    Optional<ShopUser> findByEmail(String email);

    /**
     * Email 是否已被註冊。
     *
     * @param email 登入 Email
     * @return 已存在時為 true
     */
    boolean existsByEmail(String email);
}
