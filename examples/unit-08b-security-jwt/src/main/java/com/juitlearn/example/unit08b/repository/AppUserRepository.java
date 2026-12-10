package com.juitlearn.example.unit08b.repository;

import com.juitlearn.example.unit08b.entity.AppUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** 使用者資料存取。 */
public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /**
     * 依帳號查詢使用者。
     *
     * @param username 登入帳號
     * @return 找到的使用者；找不到時為空
     */
    Optional<AppUser> findByUsername(String username);

    /**
     * 帳號是否已被使用。
     *
     * @param username 登入帳號
     * @return 已存在時為 true
     */
    boolean existsByUsername(String username);
}
