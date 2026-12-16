package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.PasswordResetToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 密碼重設 token 資料存取。 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    /**
     * 依 token 雜湊查詢。
     *
     * @param tokenHash token 的 SHA-256 雜湊
     * @return 找到的 token；找不到時為空
     */
    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    /**
     * 刪除某會員的全部重設 token（重新申請或重設成功後，舊連結一律失效）。
     *
     * @param userId 會員 id
     */
    @Modifying
    @Query("delete from PasswordResetToken t where t.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
