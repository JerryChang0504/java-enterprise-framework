package com.juitlearn.example.unit06.repository;

import com.juitlearn.example.unit06.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 會員的 Spring Data JPA 存取介面。
 * 繼承 {@link JpaRepository} 即可直接取得 CRUD、分頁等標準方法，不需自己寫 SQL。
 */
public interface MemberRepository extends JpaRepository<Member, Long> {
}
