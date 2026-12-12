package com.juitlearn.capstone.controller;

import com.juitlearn.capstone.dto.LoginLogResponse;
import com.juitlearn.capstone.dto.PageResponse;
import com.juitlearn.capstone.service.LoginLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 後台登入紀錄查詢 API（只有 ADMIN；授權規則在 SecurityConfig 的 /api/admin/**）。 */
@RestController
@RequestMapping("/api/admin/login-logs")
@Tag(name = "Admin Login Logs", description = "後台登入紀錄查詢（ADMIN）")
public class AdminLoginLogController {

    /** 登入紀錄業務邏輯。 */
    private final LoginLogService loginLogService;

    /**
     * 建立 Controller。
     *
     * @param loginLogService 登入紀錄服務
     */
    public AdminLoginLogController(LoginLogService loginLogService) {
        this.loginLogService = loginLogService;
    }

    /**
     * 查詢登入紀錄，新的在前。
     *
     * @param success 只看成功（true）或失敗（false）；不帶為全部
     * @param email Email 關鍵字（不分大小寫）；不帶為全部
     * @param page 頁碼（從 0 開始）
     * @param size 每頁筆數（預設 20，上限 100）
     * @return 一頁登入紀錄
     */
    @GetMapping
    @Operation(summary = "登入紀錄（可依成功/失敗、Email 篩選，分頁）")
    public PageResponse<LoginLogResponse> list(@RequestParam(required = false) Boolean success,
            @RequestParam(required = false) String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return loginLogService.search(success, email, page, size);
    }
}
