package com.juitlearn.capstone.service;

import com.juitlearn.capstone.dto.LoginLogResponse;
import com.juitlearn.capstone.dto.PageResponse;
import com.juitlearn.capstone.entity.LoginLog;
import com.juitlearn.capstone.repository.LoginLogRepository;
import java.time.LocalDateTime;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/** 登入紀錄的寫入與查詢。 */
@Service
public class LoginLogService {

    /** 登入紀錄資料存取。 */
    private final LoginLogRepository logs;

    /**
     * 建立服務。
     *
     * @param logs 登入紀錄資料存取
     */
    public LoginLogService(LoginLogRepository logs) {
        this.logs = logs;
    }

    /**
     * 記錄一次登入嘗試。
     *
     * @param email 嘗試登入的 Email（已正規化）
     * @param success 是否成功
     * @param reason 失敗原因；成功時傳 null
     * @param ip 來源 IP
     */
    public void record(String email, boolean success, String reason, String ip) {
        logs.save(new LoginLog(null, email, success, reason, ip, LocalDateTime.now()));
    }

    /**
     * 查詢登入紀錄，新的在前。
     *
     * @param success 只看成功或失敗（null 為全部）
     * @param email Email 關鍵字（null 為全部）
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數（上限 100）
     * @return 一頁登入紀錄
     */
    public PageResponse<LoginLogResponse> search(Boolean success, String email, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 100),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        String keyword = email == null ? "" : email.trim();
        return PageResponse.from(logs.search(success, keyword, pageable).map(LoginLogResponse::from));
    }
}
