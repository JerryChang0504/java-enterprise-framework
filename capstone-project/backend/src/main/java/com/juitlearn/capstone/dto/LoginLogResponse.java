package com.juitlearn.capstone.dto;

import com.juitlearn.capstone.entity.LoginLog;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** 後台登入紀錄回應。 */
@Getter
@AllArgsConstructor
public class LoginLogResponse {
    /** 紀錄 id。 */
    private Long id;
    /** 嘗試登入的 Email。 */
    private String email;
    /** 是否成功。 */
    private boolean success;
    /** 失敗原因；成功時為 null。 */
    private String reason;
    /** 來源 IP。 */
    private String ipAddress;
    /** 嘗試時間。 */
    private LocalDateTime createdAt;

    /**
     * 由 Entity 轉換。
     *
     * @param l 登入紀錄
     * @return 回應物件
     */
    public static LoginLogResponse from(LoginLog l) {
        return new LoginLogResponse(l.getId(), l.getEmail(), l.isSuccess(), l.getReason(),
                l.getIpAddress(), l.getCreatedAt());
    }
}
