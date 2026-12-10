package com.juitlearn.example.unit06c.repository;

import com.juitlearn.example.unit06c.entity.Member;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** 會員資料存取。 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    /**
     * 姓名或 Email 包含關鍵字（不分大小寫）。
     *
     * @param name 姓名關鍵字
     * @param email Email 關鍵字
     * @return 符合的會員
     */
    List<Member> findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(String name, String email);

    /**
     * Email 是否已存在。
     *
     * @param email Email
     * @return 已存在時為 true
     */
    boolean existsByEmail(String email);
}
