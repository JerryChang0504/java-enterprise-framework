package com.juitlearn.capstone.repository;

import com.juitlearn.capstone.entity.LoginLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 登入紀錄資料存取。 */
public interface LoginLogRepository extends JpaRepository<LoginLog, Long> {

    /**
     * 依條件查詢登入紀錄；條件為 null 代表不篩選。
     *
     * @param success 只看成功或失敗（null 為全部）
     * @param email Email 關鍵字（null 或空字串為全部，不分大小寫）
     * @param pageable 分頁與排序條件
     * @return 一頁登入紀錄
     */
    @Query("select l from LoginLog l where (:success is null or l.success = :success)"
            + " and (:email = '' or lower(l.email) like lower(concat('%', :email, '%')))")
    Page<LoginLog> search(@Param("success") Boolean success, @Param("email") String email, Pageable pageable);
}
