package com.juitlearn.example.unit06c.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.juitlearn.example.unit06c.entity.Member;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

/** MemberRepository 的切片測試：只啟動 JPA 與 H2，驗證自訂查詢與資料庫限制。每個測試結束會自動回滾。 */
@DataJpaTest
class MemberRepositoryTest {

    /** 受測的 Repository。 */
    @Autowired
    private MemberRepository repository;

    /** 每個測試前清空並準備兩筆固定資料。 */
    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.save(new Member(null, "王小明", "wang@example.com"));
        repository.save(new Member(null, "Alice Lee", "alice@example.com"));
    }

    /** 姓名比對不分大小寫。 */
    @Test
    @DisplayName("搜尋姓名：不分大小寫")
    void searchByNameIgnoresCase() {
        List<Member> result = repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("ALICE", "ALICE");

        assertThat(result).extracting(Member::getEmail).containsExactly("alice@example.com");
    }

    /** Email 也能被搜尋到（OR 條件）。 */
    @Test
    @DisplayName("搜尋：Email 包含關鍵字也算符合")
    void searchByEmail() {
        List<Member> result = repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("wang@", "wang@");

        assertThat(result).extracting(Member::getName).containsExactly("王小明");
    }

    /** 查不到時是空清單。 */
    @Test
    @DisplayName("搜尋：查無資料回傳空清單")
    void searchNoMatchReturnsEmptyList() {
        assertThat(repository.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase("zzz", "zzz")).isEmpty();
    }

    /** 資料庫的 unique 限制要擋住重複 Email。 */
    @Test
    @DisplayName("Email 唯一限制：重複儲存會失敗")
    void duplicateEmailViolatesUniqueConstraint() {
        assertThatThrownBy(() -> repository.saveAndFlush(new Member(null, "Other", "wang@example.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
