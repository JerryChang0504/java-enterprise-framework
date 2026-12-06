package com.juitlearn.example.unit08.repository;

import com.juitlearn.example.unit08.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 帳戶的 Spring Data JPA 存取介面。
 * 主鍵型別是 String（對應 {@link Account#getOwner()}）。
 */
public interface AccountRepository extends JpaRepository<Account, String> {
}
