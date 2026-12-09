package com.juitlearn.example.googlelogin.dto;

import java.time.LocalDateTime;

import com.juitlearn.example.googlelogin.entity.LoginLog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 登入紀錄回應資料。
 */
@Getter
@AllArgsConstructor
@Schema(description = "登入紀錄")
public class LoginLogResponse {

    /** 紀錄主鍵 */
    @Schema(description = "紀錄主鍵", example = "1")
    private Long id;

    /** 登入時間 */
    @Schema(description = "登入時間")
    private LocalDateTime loginAt;

    /** 來源 IP */
    @Schema(description = "來源 IP", example = "127.0.0.1")
    private String ipAddress;

    /** 瀏覽器 User-Agent */
    @Schema(description = "瀏覽器 User-Agent")
    private String userAgent;

    /**
     * 由 Entity 轉成回應物件。
     *
     * @param log 登入紀錄 Entity
     * @return 回應物件
     */
    public static LoginLogResponse from(LoginLog log) {
        return new LoginLogResponse(log.getId(), log.getLoginAt(), log.getIpAddress(), log.getUserAgent());
    }
}
